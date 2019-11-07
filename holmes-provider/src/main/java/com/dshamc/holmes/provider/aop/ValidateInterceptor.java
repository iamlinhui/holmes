package com.dshamc.holmes.provider.aop;

import com.alibaba.fastjson.JSON;
import com.dshamc.holmes.provider.pojo.Holmes;
import com.dshamc.holmes.provider.pojo.StrategyNode;
import com.dshamc.holmes.provider.utils.AssertUtil;
import com.dshamc.holmes.provider.executor.ValidHandler;
import com.dshamc.holmes.provider.utils.SpElUtil;
import com.google.common.collect.*;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.stereotype.Component;
import org.springframework.ui.Model;
import org.springframework.util.StopWatch;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.Objects;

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
public class ValidateInterceptor implements Ordered {

    private String strategy = "{\"nodeKey\":\"inExpectCalc\",\"strategy\":{\"enumStrategyList\":[],\"open\":true,\"spElExpressionList\":[\"T(com.dshamc.holmes.provider.check.SpringCheck).check(#expectCalcDetail,#type)\"],\"valueType\":\"ROOT\"},\"strategyNodeList\":[{\"nodeKey\":\"com.dshamc.cia.clearing.domain.ExpectCalcDetail\",\"strategy\":{\"allowNull\":false,\"description\":\"\",\"enumStrategyList\":[],\"open\":true,\"spElExpressionList\":[],\"valueType\":\"DOMAIN\"},\"strategyNodeList\":[{\"nodeKey\":\"order\",\"strategy\":{\"allowNull\":false,\"description\":\"\",\"enumStrategyList\":[],\"open\":true,\"spElExpressionList\":[],\"valueType\":\"DOMAIN\"},\"strategyNodeList\":[{\"nodeKey\":\"loanChannelId\",\"strategy\":{\"allowNull\":false,\"defaultValue\":0,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":1150,\"minLength\":1150,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"INTEGER\"},\"strategyNodeList\":[]},{\"nodeKey\":\"thirdChannelId\",\"strategy\":{\"allowNull\":false,\"defaultValue\":\"\",\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"pattern\":\"\",\"spElExpressionList\":[],\"valueType\":\"STRING\"},\"strategyNodeList\":[]},{\"nodeKey\":\"assetId\",\"strategy\":{\"allowNull\":false,\"defaultValue\":\"\",\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"pattern\":\"\",\"spElExpressionList\":[],\"valueType\":\"STRING\"},\"strategyNodeList\":[]},{\"nodeKey\":\"cusOrderId\",\"strategy\":{\"allowNull\":false,\"defaultValue\":\"\",\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"pattern\":\"\",\"spElExpressionList\":[],\"valueType\":\"STRING\"},\"strategyNodeList\":[]},{\"nodeKey\":\"capitalOrderId\",\"strategy\":{\"allowNull\":false,\"defaultValue\":\"\",\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"pattern\":\"\",\"spElExpressionList\":[],\"valueType\":\"STRING\"},\"strategyNodeList\":[]},{\"nodeKey\":\"orderType\",\"strategy\":{\"allowNull\":false,\"description\":\"\",\"enumStrategyList\":[],\"open\":true,\"spElExpressionList\":[],\"valueType\":\"ENUM\"},\"strategyNodeList\":[]},{\"nodeKey\":\"subOrderType\",\"strategy\":{\"allowNull\":false,\"description\":\"\",\"enumStrategyList\":[],\"open\":true,\"spElExpressionList\":[],\"valueType\":\"ENUM\"},\"strategyNodeList\":[]},{\"nodeKey\":\"loanTerm\",\"strategy\":{\"allowNull\":false,\"defaultValue\":0,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":12,\"minLength\":1,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"INTEGER\"},\"strategyNodeList\":[]},{\"nodeKey\":\"loanAmount\",\"strategy\":{\"allowNull\":false,\"defaultValue\":0,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"LONG\"},\"strategyNodeList\":[]},{\"nodeKey\":\"paymentTime\",\"strategy\":{\"allowNull\":false,\"defaultValue\":-28800000,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":1861891200000,\"minLength\":-28800000,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"DATE\"},\"strategyNodeList\":[]},{\"nodeKey\":\"capitalPlanId\",\"strategy\":{\"allowNull\":false,\"defaultValue\":\"\",\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"pattern\":\"\",\"spElExpressionList\":[],\"valueType\":\"STRING\"},\"strategyNodeList\":[]},{\"nodeKey\":\"loanName\",\"strategy\":{\"allowNull\":false,\"defaultValue\":\"\",\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"pattern\":\"\",\"spElExpressionList\":[],\"valueType\":\"STRING\"},\"strategyNodeList\":[]},{\"nodeKey\":\"cusRate\",\"strategy\":{\"allowNull\":false,\"defaultValue\":0,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"INTEGER\"},\"strategyNodeList\":[]},{\"nodeKey\":\"annualRate\",\"strategy\":{\"allowNull\":false,\"defaultValue\":0,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"INTEGER\"},\"strategyNodeList\":[]},{\"nodeKey\":\"capitalRate\",\"strategy\":{\"allowNull\":false,\"defaultValue\":0,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"INTEGER\"},\"strategyNodeList\":[]},{\"nodeKey\":\"firstRepayDate\",\"strategy\":{\"allowNull\":false,\"defaultValue\":-28800000,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":1861891200000,\"minLength\":-28800000,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"DATE\"},\"strategyNodeList\":[]},{\"nodeKey\":\"fixedRepayDay\",\"strategy\":{\"allowNull\":false,\"defaultValue\":0,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"INTEGER\"},\"strategyNodeList\":[]},{\"nodeKey\":\"fixedBillDay\",\"strategy\":{\"allowNull\":false,\"defaultValue\":0,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"INTEGER\"},\"strategyNodeList\":[]},{\"nodeKey\":\"orderTime\",\"strategy\":{\"allowNull\":false,\"defaultValue\":-28800000,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":1861891200000,\"minLength\":-28800000,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"DATE\"},\"strategyNodeList\":[]},{\"nodeKey\":\"applyPayDate\",\"strategy\":{\"allowNull\":false,\"defaultValue\":-28800000,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":1861891200000,\"minLength\":-28800000,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"DATE\"},\"strategyNodeList\":[]},{\"nodeKey\":\"loanDays\",\"strategy\":{\"allowNull\":false,\"defaultValue\":0,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"INTEGER\"},\"strategyNodeList\":[]},{\"nodeKey\":\"insureModeNo\",\"strategy\":{\"allowNull\":false,\"defaultValue\":\"\",\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"pattern\":\"\",\"spElExpressionList\":[],\"valueType\":\"STRING\"},\"strategyNodeList\":[]}]},{\"nodeKey\":\"cusExpectRepays\",\"strategy\":{\"allowNull\":false,\"defaultValue\":[],\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":12,\"minLength\":1,\"open\":true,\"spElExpressionList\":[\"#cusExpectRepays?.size() eq #cusExpectRepays.?[loanTerm eq #cusExpectRepays?.size()].size()\"],\"valueType\":\"ARRAY\"},\"strategyNodeList\":[{\"nodeKey\":\"cusExpectRepays\",\"strategy\":{\"allowNull\":false,\"description\":\"\",\"enumStrategyList\":[],\"open\":true,\"spElExpressionList\":[],\"valueType\":\"DOMAIN\"},\"strategyNodeList\":[{\"nodeKey\":\"loanChannelId\",\"strategy\":{\"allowNull\":false,\"defaultValue\":0,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":1150,\"minLength\":1150,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"INTEGER\"},\"strategyNodeList\":[]},{\"nodeKey\":\"thirdChannelId\",\"strategy\":{\"allowNull\":true,\"defaultValue\":\"\",\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"pattern\":\"\",\"spElExpressionList\":[],\"valueType\":\"STRING\"},\"strategyNodeList\":[]},{\"nodeKey\":\"assetId\",\"strategy\":{\"allowNull\":false,\"defaultValue\":\"\",\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"pattern\":\"\",\"spElExpressionList\":[],\"valueType\":\"STRING\"},\"strategyNodeList\":[]},{\"nodeKey\":\"cusOrderId\",\"strategy\":{\"allowNull\":false,\"defaultValue\":\"\",\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"pattern\":\"\",\"spElExpressionList\":[],\"valueType\":\"STRING\"},\"strategyNodeList\":[]},{\"nodeKey\":\"capitalOrderId\",\"strategy\":{\"allowNull\":false,\"defaultValue\":\"\",\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"pattern\":\"\",\"spElExpressionList\":[],\"valueType\":\"STRING\"},\"strategyNodeList\":[]},{\"nodeKey\":\"loanTerm\",\"strategy\":{\"allowNull\":false,\"defaultValue\":0,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":12,\"minLength\":1,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"INTEGER\"},\"strategyNodeList\":[]},{\"nodeKey\":\"loanAmount\",\"strategy\":{\"allowNull\":false,\"defaultValue\":0,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":150000,\"minLength\":0,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"LONG\"},\"strategyNodeList\":[]},{\"nodeKey\":\"paymentDate\",\"strategy\":{\"allowNull\":false,\"defaultValue\":-28800000,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":1861891200000,\"minLength\":0,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"DATE\"},\"strategyNodeList\":[]},{\"nodeKey\":\"repayTerm\",\"strategy\":{\"allowNull\":false,\"defaultValue\":0,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":12,\"minLength\":1,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"INTEGER\"},\"strategyNodeList\":[]},{\"nodeKey\":\"repayDate\",\"strategy\":{\"allowNull\":false,\"defaultValue\":-28800000,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":1861891200000,\"minLength\":-28800000,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"DATE\"},\"strategyNodeList\":[]},{\"nodeKey\":\"repayTotal\",\"strategy\":{\"allowNull\":false,\"defaultValue\":0,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"LONG\"},\"strategyNodeList\":[]},{\"nodeKey\":\"repayPrincipal\",\"strategy\":{\"allowNull\":false,\"defaultValue\":0,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"LONG\"},\"strategyNodeList\":[]},{\"nodeKey\":\"repayFee\",\"strategy\":{\"allowNull\":false,\"defaultValue\":0,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"LONG\"},\"strategyNodeList\":[]},{\"nodeKey\":\"notRepayPrincipal\",\"strategy\":{\"allowNull\":false,\"defaultValue\":0,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"LONG\"},\"strategyNodeList\":[]}]}]},{\"nodeKey\":\"regressFlag\",\"strategy\":{\"allowNull\":false,\"defaultValue\":0,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"INTEGER\"},\"strategyNodeList\":[]}]},{\"nodeKey\":\"java.lang.Integer\",\"strategy\":{\"allowNull\":false,\"defaultValue\":0,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":10000,\"minLength\":0,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"INTEGER\"},\"strategyNodeList\":[]}]}";

    private Table<String, Integer, StrategyNode> strategyNodeTable = HashBasedTable.create();

    @PostConstruct
    public void init() {
        StrategyNode rootStrategyNode = JSON.parseObject(strategy, StrategyNode.class);
        strategyNodeTable.put("inExpectCalc", 1150, rootStrategyNode);
    }



    @Resource
    private ValidHandler validHandler;


    @Around(value = "@annotation(holmes)")
    public Object around(ProceedingJoinPoint joinPoint, Holmes holmes) throws Throwable {

        MethodSignature methodSignature = (MethodSignature) joinPoint.getSignature();
        Method method = methodSignature.getMethod();
        if (AnnotationUtils.findAnnotation(method, Holmes.class) == null || !holmes.required()) {
            return joinPoint.proceed();
        }


        StopWatch stopWatch = new StopWatch(String.format("开始%s校验", holmes.describe()));


        stopWatch.start("获取渠道规则");
        // 校验策略 key 注意 形参列表必须得有带渠道号的参数
        String strategyKey = holmes.strategyKey();
        String channelExpression = holmes.channelExpression();
        Integer channelId = SpElUtil.parse(channelExpression, method, joinPoint.getArgs(),Integer.class);
        StrategyNode rootStrategyNode = strategyNodeTable.get(strategyKey, channelId);
        stopWatch.stop();

        AssertUtil.notNull(rootStrategyNode, String.format("渠道号%s的%s校验规则为空", channelId, strategyKey));

        if (Objects.equals(rootStrategyNode.getStrategy().getOpen(), Boolean.FALSE)) {
            joinPoint.proceed();
        }

        stopWatch.start("节点自定义校验");
        // 节点自定义校验 一般做跨对象之间的组合校验 使用自定义的组合校验 SpEl eg:T(com.dshamc.holmes.provider.check.SpringCheck).check(#cusExpectRepays)
        List<String> spElExpressionList = rootStrategyNode.getStrategy().getSpElExpressionList();
        for (String rootSpElExpression : spElExpressionList) {
            Boolean result = SpElUtil.parse(rootSpElExpression, method, joinPoint.getArgs(),Boolean.class);
            AssertUtil.isTrue(result, String.format("%s表达式校验失败", rootSpElExpression));
        }
        stopWatch.stop();


        stopWatch.start("子节点校验");
        // 子节点规则
        List<StrategyNode> strategyNodeList = rootStrategyNode.getStrategyNodeList();
        Map<String, StrategyNode> stringStrategyNodeMap = Maps.uniqueIndex(strategyNodeList, StrategyNode::getNodeKey);

        // 过滤不需要校验的参数
        List<Object> argumentList = getArguments(joinPoint.getArgs());

        for (Object obj : argumentList) {

            Class<?> clazz = obj.getClass();
            StrategyNode strategyNode = stringStrategyNodeMap.get(clazz.getName());

            // 校验子节点
            validHandler.valid(obj, strategyNode);
        }
        stopWatch.stop();


        log.info(stopWatch.prettyPrint());

        return joinPoint.proceed();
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
        if (HttpServletRequest.class.isAssignableFrom(arg.getClass())) {
            return true;
        }
        if (HttpServletResponse.class.isAssignableFrom(arg.getClass())) {
            return true;
        }
        if (HttpSession.class.isAssignableFrom(arg.getClass())) {
            return true;
        }
        if (Model.class.isAssignableFrom(arg.getClass())) {
            return true;
        }
        // ...


        return false;
    }

    @Override
    public int getOrder() {
        return -1;
    }
}
