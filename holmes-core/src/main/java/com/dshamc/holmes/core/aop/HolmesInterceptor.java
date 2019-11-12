package com.dshamc.holmes.core.aop;

import com.dshamc.cia.commons.exception.CiaException;
import com.dshamc.holmes.core.config.HolmesProperties;
import com.dshamc.holmes.core.executor.HolmesHandler;
import com.dshamc.holmes.core.pojo.Holmes;
import com.dshamc.holmes.core.pojo.StrategyNode;
import com.dshamc.holmes.core.pojo.ValidateResult;
import com.dshamc.holmes.core.utils.SpElUtil;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.stereotype.Component;
import org.springframework.ui.Model;
import org.springframework.util.Assert;
import org.springframework.util.StopWatch;

import javax.annotation.Resource;
import java.lang.reflect.Method;
import java.util.*;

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

    @Around(value = "@annotation(holmes)")
    public Object around(ProceedingJoinPoint joinPoint, Holmes holmes) throws Throwable {

        MethodSignature methodSignature = (MethodSignature) joinPoint.getSignature();
        Method method = methodSignature.getMethod();
        if (AnnotationUtils.findAnnotation(method, Holmes.class) == null || !holmes.required()) {
            return joinPoint.proceed();
        }

        ValidateResult validateResult = ValidateResult.getInstance();
        StopWatch stopWatch = new StopWatch(String.format("开始%s校验", holmes.describe()));

        // 入参校验
        inValid(joinPoint, holmes, method, validateResult, stopWatch);

        if (!validateResult.isValid()) {
            throw new CiaException(validateResult.toString());
        }

        Object result = outValid(joinPoint, holmes, method, validateResult, stopWatch);

        log.debug("\n{}", stopWatch.prettyPrint());

        if (!validateResult.isValid()) {
            throw new CiaException(validateResult.toString());
        }
        return result;
    }

    /**
     * 出参校验
     *
     * @param
     * @return
     * @author lynn
     * @date 2019/11/12 19:29
     * @since v1.0.0
     */
    private Object outValid(ProceedingJoinPoint joinPoint, Holmes holmes, Method method, ValidateResult validateResult, StopWatch stopWatch) throws Throwable {

        // 执行结果
        Object result = joinPoint.proceed();

        //出参校验
        stopWatch.start(String.format("获取出参[%s]规则", holmes.outStrategyKey()));
        StrategyNode resultStrategyNode = holmesProperties.getStrategyNodeTable().get(holmes.outStrategyKey());
        stopWatch.stop();
        Assert.notNull(resultStrategyNode, String.format("%s校验规则为空", holmes.outStrategyKey()));

        if (Objects.equals(resultStrategyNode.getStrategy().getOpen(), Boolean.FALSE)) {
            return result;
        }

        stopWatch.start("出参节点自定义校验");
        // 节点自定义校验 一般做跨对象之间的组合校验 使用自定义的组合校验 SpEl eg:T(com.dshamc.holmes.provider.check.CapitalExpectRepayCheck).check(#expectCalcDetail,#result)
        Set<String> spElExpressionList = resultStrategyNode.getStrategy().getSpElExpressionList();
        for (String resultSpElExpression : spElExpressionList) {
            // 注意 : 这里的result key值为约定的值
            Boolean spElResult = SpElUtil.parse(resultSpElExpression, method, ImmutableMap.of("result", result), joinPoint.getArgs(), Boolean.class);
            validateResult.isTrueError(spElResult, String.format("%s表达式校验失败", resultSpElExpression));
        }
        stopWatch.stop();


        stopWatch.start("出参子节点校验");
        // 子节点规则 默认一个子节点
        List<StrategyNode> strategyNodeList = resultStrategyNode.getStrategyNodeList();
        StrategyNode strategyNode = strategyNodeList.stream().findFirst().orElse(null);

        // 校验子节点
        validHandler.valid(result, strategyNode, validateResult);
        stopWatch.stop();

        return result;
    }

    /**
     * 入参校验
     *
     * @param
     * @return
     * @throws
     * @author lynn
     * @date 2019/11/12 16:37
     * @since v1.0.0
     */
    private void inValid(ProceedingJoinPoint joinPoint, Holmes holmes, Method method, ValidateResult validateResult, StopWatch stopWatch) throws Exception {

        stopWatch.start(String.format("获取入参[%s]规则", holmes.inStrategyKey()));
        // 校验策略 key 注意 形参列表必须得有带渠道号的参数
        String strategyKey = holmes.inStrategyKey();
        StrategyNode rootStrategyNode = holmesProperties.getStrategyNodeTable().get(strategyKey);
        stopWatch.stop();

        Assert.notNull(rootStrategyNode, String.format("%s校验规则为空", strategyKey));

        if (Objects.equals(rootStrategyNode.getStrategy().getOpen(), Boolean.FALSE)) {
            return;
        }

        stopWatch.start("入参节点自定义校验");
        // 节点自定义校验 一般做跨对象之间的组合校验 使用自定义的组合校验 SpEl eg:T(com.dshamc.holmes.provider.check.SpringCheck).check(#expectCalcDetail,#type)
        Set<String> spElExpressionList = rootStrategyNode.getStrategy().getSpElExpressionList();
        for (String rootSpElExpression : spElExpressionList) {
            Boolean result = SpElUtil.parse(rootSpElExpression, method, joinPoint.getArgs(), Boolean.class);
            validateResult.isTrueError(result, String.format("%s表达式校验失败", rootSpElExpression));
        }
        stopWatch.stop();


        stopWatch.start("入参子节点校验");
        // 子节点规则
        List<StrategyNode> strategyNodeList = rootStrategyNode.getStrategyNodeList();
        Map<String, StrategyNode> stringStrategyNodeMap = Maps.uniqueIndex(strategyNodeList, StrategyNode::getNodeKey);

        // 过滤不需要校验的参数
        List<Object> argumentList = getArguments(joinPoint.getArgs());

        for (Object obj : argumentList) {

            Class<?> clazz = obj.getClass();
            StrategyNode strategyNode = stringStrategyNodeMap.get(clazz.getName());

            // 校验子节点
            validHandler.valid(obj, strategyNode, validateResult);
        }
        stopWatch.stop();
    }

    private List<Object> getArguments(Object[] arguments) {
        List<Object> args = Lists.newArrayList();
        for (Object arg : arguments) {
            if (arg == null) {
                continue;
            }
            if (!isExclude(arg)) {
                args.add(arg);
            }
        }
        return args;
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

    @Override
    public int getOrder() {
        return -100;
    }
}
