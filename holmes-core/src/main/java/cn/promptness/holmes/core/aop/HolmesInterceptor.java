package cn.promptness.holmes.core.aop;

import cn.promptness.holmes.core.config.HolmesProperties;
import cn.promptness.holmes.core.exception.HolmesException;
import cn.promptness.holmes.core.executor.HolmesHandler;
import cn.promptness.holmes.core.pojo.*;
import cn.promptness.holmes.core.utils.SpElUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.ImmutableMap;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.core.ParameterNameDiscoverer;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.ui.Model;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StopWatch;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * 拦截器
 *
 * @author lynn
 * @date 2019/11/4 14:11
 * @since v1.0.0
 */
@Aspect
@Slf4j
@Component
public class HolmesInterceptor implements Ordered {

    @Resource
    private HolmesProperties holmesProperties;
    @Resource
    private HolmesHandler validHandler;
    @Resource
    private ApplicationEventPublisher eventPublisher;

    private static final ParameterNameDiscoverer DISCOVERER = new DefaultParameterNameDiscoverer();


    /**
     * 切面 执行门面方法
     *
     * @param joinPoint 切点
     * @param holmes    标签
     * @return 执行结果
     * @author lynn
     * @date 2019/12/9 10:39
     * @since v1.0.0
     */
    @Around(value = "@annotation(holmes)")
    public Object around(ProceedingJoinPoint joinPoint, Holmes holmes) throws Throwable {

        MethodSignature methodSignature = (MethodSignature) joinPoint.getSignature();
        Method method = methodSignature.getMethod();
        if (!holmes.required()) {
            return joinPoint.proceed();
        }

        ValidateResult validateResult = ValidateResult.getInstance();
        StopWatch stopWatch = this.buildStopWatch(joinPoint, holmes, method, validateResult);

        // 入参校验
        this.inValid(joinPoint, holmes, method, validateResult, stopWatch);

        // 入参告警
        this.warningIn(joinPoint, validateResult, stopWatch, holmes);

        // 出参校验
        Object result = this.outValid(joinPoint, holmes, method, validateResult, stopWatch);

        if (holmesProperties.isPrintSwitch()) {
            log.info("\n{}", stopWatch.prettyPrint());
        }

        // 出参告警
        this.warningOut(joinPoint, validateResult, result, holmes);

        return result;
    }

    /**
     * 出参告警
     *
     * @param joinPoint      切点
     * @param validateResult 校验收集器
     * @param result         执行结果
     * @param holmes         校验标识
     * @author lynn
     * @date 2019/12/9 10:36
     * @since v1.0.0
     */
    private void warningOut(ProceedingJoinPoint joinPoint, ValidateResult validateResult, Object result, Holmes holmes) {

        this.publishMessage(joinPoint, validateResult, result, holmes, ValidateType.OUT_VALIDATE);

        if (!validateResult.isValid() && !holmesProperties.isAlarmSwitch()) {
            throw new HolmesException("{0}出参合法校验不通过:[{1}]", holmes.describe(), validateResult.toString());
        }
    }

    /**
     * 入参告警
     *
     * @param joinPoint      切点
     * @param validateResult 结果收集
     * @param stopWatch      耗时计数器
     * @param holmes         校验标识
     * @author lynn
     * @date 2019/12/9 10:37
     * @since v1.0.0
     */
    private void warningIn(ProceedingJoinPoint joinPoint, ValidateResult validateResult, StopWatch stopWatch, Holmes holmes) {

        this.publishMessage(joinPoint, validateResult, null, holmes, ValidateType.IN_VALIDATE);

        if (!validateResult.isValid() && !holmesProperties.isAlarmSwitch()) {
            if (holmesProperties.isPrintSwitch()) {
                log.info("\n{}", stopWatch.prettyPrint());
            }
            throw new HolmesException("{0}入参校验不通过:[{1}]", holmes.describe(), validateResult.toString());
        }

        // 清空告警集合 为了区别是入参告警还是结果告警
        validateResult.getAlarmList().clear();
        // 清空校验集合 为了区别是入参校验还是结果校验
        validateResult.getErrorList().clear();
    }

    /**
     * 出参校验
     *
     * @author lynn
     * @date 2019/11/12 19:29
     * @since v1.0.0
     */
    private Object outValid(ProceedingJoinPoint joinPoint, Holmes holmes, Method method, ValidateResult validateResult, StopWatch stopWatch) throws Throwable {

        // fix 执行前先将请求参数缓存下来 存在篡改形参列表引用堆内对象的属性值的可能
        Object[] args = joinPoint.getArgs();

        // 执行结果
        Object result = joinPoint.proceed();

        //出参校验
        if (stopWatch != null) {
            stopWatch.start(String.format("获取出参[%s/%s]规则", holmes.outStrategyKey(), holmes.outDefaultStrategyKey()));
        }
        StrategyNode resultStrategyNode = this.getStrategyNode(joinPoint, method, holmes.outStrategyKey(), holmes.outDefaultStrategyKey());
        if (stopWatch != null) {
            stopWatch.stop();
        }
        if (resultStrategyNode == null) {
            throw new IllegalArgumentException(String.format("%s/%s校验规则为空", holmes.outStrategyKey(), holmes.outDefaultStrategyKey()));
        }

        if (Objects.equals(resultStrategyNode.getStrategy().getOpen(), Boolean.FALSE)) {
            return result;
        }

        validateResult.setStrategyKey(resultStrategyNode.getNodeKey());

        // 节点自定义校验 一般做跨对象之间的组合校验 使用自定义的组合校验 SpEl eg:T(com.dshamc.holmes.provider.check.CapitalExpectRepayCheck).check(#expectCalcDetail,#result)
        Set<String> spElExpressionList = resultStrategyNode.getStrategy().getSpElExpressionList();
        if (!CollectionUtils.isEmpty(spElExpressionList)) {
            if (stopWatch != null) {
                stopWatch.start("出参节点自定义校验");
            }
            for (String resultSpElExpression : spElExpressionList) {
                // 注意 : 这里的result key值为约定的值
                SpElUtil.parse(resultSpElExpression, method, ImmutableMap.of("result", result, "validateResult", validateResult), args, Boolean.class);
            }
            if (stopWatch != null) {
                stopWatch.stop();
            }
        }


        // 子节点规则 默认一个子节点
        List<StrategyNode> strategyNodeList = resultStrategyNode.getStrategyNodeList();
        if (CollectionUtils.isEmpty(strategyNodeList)) {
            // 子节点规则为空
            log.warn("[{}]ROOT节点的子节点规则为空", holmes.outStrategyKey());
            return result;
        }

        StrategyNode strategyNode = strategyNodeList.get(0);

        if (stopWatch != null) {
            stopWatch.start("出参子节点校验");
        }
        // 校验子节点
        validHandler.valid(result, strategyNode, validateResult);
        if (stopWatch != null) {
            stopWatch.stop();
        }

        return result;
    }

    /**
     * 入参校验
     *
     * @param joinPoint      切点
     * @param validateResult 结果收集
     * @param stopWatch      耗时计数器
     * @param holmes         校验标识
     * @throws Exception 可能是SpEl异常
     * @author lynn
     * @date 2019/11/12 16:37
     * @since v1.0.0
     */
    private void inValid(ProceedingJoinPoint joinPoint, Holmes holmes, Method method, ValidateResult validateResult, StopWatch stopWatch) throws Exception {

        if (stopWatch != null) {
            stopWatch.start(String.format("获取入参[%s/%s]规则", holmes.inStrategyKey(), holmes.inDefaultStrategyKey()));
        }
        StrategyNode rootStrategyNode = this.getStrategyNode(joinPoint, method, holmes.inStrategyKey(), holmes.inDefaultStrategyKey());
        if (stopWatch != null) {
            stopWatch.stop();
        }
        if (rootStrategyNode == null) {
            throw new IllegalArgumentException(String.format("%s/%s校验规则为空", holmes.inStrategyKey(), holmes.inDefaultStrategyKey()));
        }

        if (Objects.equals(rootStrategyNode.getStrategy().getOpen(), Boolean.FALSE)) {
            return;
        }
        validateResult.setStrategyKey(rootStrategyNode.getNodeKey());

        // 节点自定义校验 一般做跨对象之间的组合校验 使用自定义的组合校验 SpEl eg:T(com.dshamc.holmes.provider.check.SpringCheck).check(#expectCalcDetail,#type)
        Set<String> spElExpressionList = rootStrategyNode.getStrategy().getSpElExpressionList();
        if (!CollectionUtils.isEmpty(spElExpressionList)) {
            if (stopWatch != null) {
                stopWatch.start("入参节点自定义校验");
            }
            for (String rootSpElExpression : spElExpressionList) {
                SpElUtil.parse(rootSpElExpression, method, ImmutableMap.<String, Object>of("validateResult", validateResult), joinPoint.getArgs(), Boolean.class);
            }
            if (stopWatch != null) {
                stopWatch.stop();
            }
        }


        if (stopWatch != null) {
            stopWatch.start("入参子节点校验");
        }
        // 子节点规则（索引缓存）；按形参名匹配，null与Model参数跳过
        Map<String, StrategyNode> childMap = rootStrategyNode.childMap();
        String[] parameterNames = DISCOVERER.getParameterNames(method);
        Object[] args = joinPoint.getArgs();
        if (parameterNames != null) {
            for (int i = 0; i < parameterNames.length && i < args.length; i++) {
                Object arg = args[i];
                if (arg == null || isExclude(arg)) {
                    continue;
                }
                validHandler.valid(arg, childMap.get(parameterNames[i]), validateResult);
            }
        }
        if (stopWatch != null) {
            stopWatch.stop();
        }
    }


    /**
     * 全局定义过滤哪些参数
     *
     * @param arg 入参
     * @return 是否过滤
     * @author lynn
     * @date 2019/11/4 14:24
     * @since v1.0.0
     */
    private boolean isExclude(Object arg) {

        if (Model.class.isAssignableFrom(arg.getClass())) {
            return true;
        }
        // ...


        return false;
    }

    private StopWatch buildStopWatch(ProceedingJoinPoint joinPoint, Holmes holmes, Method method, ValidateResult validateResult) {
        String uniqueKey = holmes.uniqueKey();
        if (!StringUtils.isEmpty(uniqueKey)) {
            try {
                String uniqueValue = SpElUtil.parse(uniqueKey, method, joinPoint.getArgs(), String.class);
                validateResult.setUniqueValue(uniqueValue);
            } catch (Exception e) {
                log.error("生成校验标识异常{}", e.getMessage());

            }
        }
        // 未开启耗时打印时不构建StopWatch，省去每次调用的计时与任务名拼接
        return holmesProperties.isPrintSwitch() ? new StopWatch(String.format("开始%s校验", holmes.describe())) : null;
    }


    /**
     * 发送全局的校验消息
     *
     * @author lynn
     * @date 2020/3/31 10:20
     * @since v1.0.0
     */
    private void publishMessage(ProceedingJoinPoint joinPoint, ValidateResult validateResult, Object result, Holmes holmes, ValidateType validateType) {

        if (!validateResult.isAlarm() && validateResult.isValid()) {
            return;
        }
        MessageCarrier messageCarrier = new MessageCarrier();
        messageCarrier.setStrategyKey(validateResult.getStrategyKey());
        messageCarrier.setUniqueKey(validateResult.getUniqueValue());
        messageCarrier.setRequest(joinPoint.getArgs() != null ? JSON.toJSONString(joinPoint.getArgs()) : null);
        messageCarrier.setResponse(result != null ? JSON.toJSONString(result) : null);
        messageCarrier.getExceptionList().addAll(validateResult.getErrorList());
        messageCarrier.getAlarmList().addAll(validateResult.getAlarmList());
        messageCarrier.setService(holmes.describe());
        messageCarrier.setType(validateType.getCode());
        messageCarrier.setUserArray(holmesProperties.getUserArray());
        messageCarrier.setMqTopic(holmesProperties.getMessageTopic());
        eventPublisher.publishEvent(messageCarrier);
    }

    private StrategyNode getStrategyNode(ProceedingJoinPoint joinPoint, Method method, String... strategyNodeKeys) {
        // 校验策略 key 注意 形参列表必须得有带渠道号的参数
        for (String strategyNodeKey : strategyNodeKeys) {
            if (StringUtils.isEmpty(strategyNodeKey)) {
                continue;
            }
            String realStrategyKey = SpElUtil.parse(strategyNodeKey, method, joinPoint.getArgs(), String.class);
            if (StringUtils.isEmpty(realStrategyKey)) {
                continue;
            }
            StrategyNode rootStrategyNode = holmesProperties.getStrategyNodeTable().get(realStrategyKey);

            if (rootStrategyNode == null) {
                continue;
            }
            return rootStrategyNode;
        }

        return null;
    }

    @Override
    public int getOrder() {
        return -100;
    }
}
