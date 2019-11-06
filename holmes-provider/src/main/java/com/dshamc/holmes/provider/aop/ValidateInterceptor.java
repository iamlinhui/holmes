package com.dshamc.holmes.provider.aop;

import com.alibaba.fastjson.JSON;
import com.dshamc.holmes.Holmes;
import com.dshamc.holmes.SpElUtil;
import com.dshamc.holmes.StrategyNode;
import com.dshamc.holmes.ValueType;
import com.dshamc.holmes.provider.executor.ValidHandler;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.stereotype.Component;
import org.springframework.ui.Model;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.xml.validation.ValidatorHandler;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;

/**
 * @author lynn
 * @date 2019/11/4 14:11
 * @since v1.0.0
 */
@Aspect
@Component
public class ValidateInterceptor implements Ordered {

    private String strategy = "{\"nodeKey\":\"inExpectCalc\",\"strategyNodeList\":[{\"nodeKey\":\"com.dshamc.cia.clearing.domain.ExpectCalcDetail\",\"strategy\":{\"allowNull\":false,\"description\":\"\",\"enumStrategyList\":[],\"open\":true,\"spElExpressionList\":[],\"valueType\":\"DOMAIN\"},\"strategyNodeList\":[{\"nodeKey\":\"order\",\"strategy\":{\"allowNull\":false,\"description\":\"\",\"enumStrategyList\":[],\"open\":true,\"spElExpressionList\":[],\"valueType\":\"DOMAIN\"},\"strategyNodeList\":[{\"nodeKey\":\"loanChannelId\",\"strategy\":{\"allowNull\":false,\"defaultValue\":0,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"INTEGER\"},\"strategyNodeList\":[]},{\"nodeKey\":\"thirdChannelId\",\"strategy\":{\"allowNull\":false,\"defaultValue\":\"\",\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"pattern\":\"\",\"spElExpressionList\":[],\"valueType\":\"STRING\"},\"strategyNodeList\":[]},{\"nodeKey\":\"assetId\",\"strategy\":{\"allowNull\":false,\"defaultValue\":\"\",\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"pattern\":\"\",\"spElExpressionList\":[],\"valueType\":\"STRING\"},\"strategyNodeList\":[]},{\"nodeKey\":\"cusOrderId\",\"strategy\":{\"allowNull\":false,\"defaultValue\":\"\",\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"pattern\":\"\",\"spElExpressionList\":[],\"valueType\":\"STRING\"},\"strategyNodeList\":[]},{\"nodeKey\":\"capitalOrderId\",\"strategy\":{\"allowNull\":false,\"defaultValue\":\"\",\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"pattern\":\"\",\"spElExpressionList\":[],\"valueType\":\"STRING\"},\"strategyNodeList\":[]},{\"nodeKey\":\"orderType\",\"strategy\":{\"allowNull\":false,\"description\":\"\",\"enumStrategyList\":[],\"open\":true,\"spElExpressionList\":[],\"valueType\":\"ENUM\"},\"strategyNodeList\":[]},{\"nodeKey\":\"subOrderType\",\"strategy\":{\"allowNull\":false,\"description\":\"\",\"enumStrategyList\":[],\"open\":true,\"spElExpressionList\":[],\"valueType\":\"ENUM\"},\"strategyNodeList\":[]},{\"nodeKey\":\"loanTerm\",\"strategy\":{\"allowNull\":false,\"defaultValue\":0,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"INTEGER\"},\"strategyNodeList\":[]},{\"nodeKey\":\"loanAmount\",\"strategy\":{\"allowNull\":false,\"defaultValue\":0,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"LONG\"},\"strategyNodeList\":[]},{\"nodeKey\":\"paymentTime\",\"strategy\":{\"allowNull\":false,\"defaultValue\":-28800000,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":1861891200000,\"minLength\":-28800000,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"DATE\"},\"strategyNodeList\":[]},{\"nodeKey\":\"capitalPlanId\",\"strategy\":{\"allowNull\":false,\"defaultValue\":\"\",\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"pattern\":\"\",\"spElExpressionList\":[],\"valueType\":\"STRING\"},\"strategyNodeList\":[]},{\"nodeKey\":\"loanName\",\"strategy\":{\"allowNull\":false,\"defaultValue\":\"\",\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"pattern\":\"\",\"spElExpressionList\":[],\"valueType\":\"STRING\"},\"strategyNodeList\":[]},{\"nodeKey\":\"cusRate\",\"strategy\":{\"allowNull\":false,\"defaultValue\":0,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"INTEGER\"},\"strategyNodeList\":[]},{\"nodeKey\":\"annualRate\",\"strategy\":{\"allowNull\":false,\"defaultValue\":0,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"INTEGER\"},\"strategyNodeList\":[]},{\"nodeKey\":\"capitalRate\",\"strategy\":{\"allowNull\":false,\"defaultValue\":0,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"INTEGER\"},\"strategyNodeList\":[]},{\"nodeKey\":\"firstRepayDate\",\"strategy\":{\"allowNull\":false,\"defaultValue\":-28800000,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":1861891200000,\"minLength\":-28800000,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"DATE\"},\"strategyNodeList\":[]},{\"nodeKey\":\"fixedRepayDay\",\"strategy\":{\"allowNull\":false,\"defaultValue\":0,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"INTEGER\"},\"strategyNodeList\":[]},{\"nodeKey\":\"fixedBillDay\",\"strategy\":{\"allowNull\":false,\"defaultValue\":0,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"INTEGER\"},\"strategyNodeList\":[]},{\"nodeKey\":\"orderTime\",\"strategy\":{\"allowNull\":false,\"defaultValue\":-28800000,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":1861891200000,\"minLength\":-28800000,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"DATE\"},\"strategyNodeList\":[]},{\"nodeKey\":\"applyPayDate\",\"strategy\":{\"allowNull\":false,\"defaultValue\":-28800000,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":1861891200000,\"minLength\":-28800000,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"DATE\"},\"strategyNodeList\":[]},{\"nodeKey\":\"loanDays\",\"strategy\":{\"allowNull\":false,\"defaultValue\":0,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"INTEGER\"},\"strategyNodeList\":[]},{\"nodeKey\":\"insureModeNo\",\"strategy\":{\"allowNull\":false,\"defaultValue\":\"\",\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"pattern\":\"\",\"spElExpressionList\":[],\"valueType\":\"STRING\"},\"strategyNodeList\":[]}]},{\"nodeKey\":\"cusExpectRepays\",\"strategy\":{\"allowNull\":false,\"defaultValue\":[],\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"ARRAY\"},\"strategyNodeList\":[{\"nodeKey\":\"cusExpectRepays\",\"strategy\":{\"allowNull\":false,\"description\":\"\",\"enumStrategyList\":[],\"open\":true,\"spElExpressionList\":[],\"valueType\":\"DOMAIN\"},\"strategyNodeList\":[{\"nodeKey\":\"loanChannelId\",\"strategy\":{\"allowNull\":false,\"defaultValue\":0,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"INTEGER\"},\"strategyNodeList\":[]},{\"nodeKey\":\"thirdChannelId\",\"strategy\":{\"allowNull\":false,\"defaultValue\":\"\",\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"pattern\":\"\",\"spElExpressionList\":[],\"valueType\":\"STRING\"},\"strategyNodeList\":[]},{\"nodeKey\":\"assetId\",\"strategy\":{\"allowNull\":false,\"defaultValue\":\"\",\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"pattern\":\"\",\"spElExpressionList\":[],\"valueType\":\"STRING\"},\"strategyNodeList\":[]},{\"nodeKey\":\"cusOrderId\",\"strategy\":{\"allowNull\":false,\"defaultValue\":\"\",\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"pattern\":\"\",\"spElExpressionList\":[],\"valueType\":\"STRING\"},\"strategyNodeList\":[]},{\"nodeKey\":\"capitalOrderId\",\"strategy\":{\"allowNull\":false,\"defaultValue\":\"\",\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"pattern\":\"\",\"spElExpressionList\":[],\"valueType\":\"STRING\"},\"strategyNodeList\":[]},{\"nodeKey\":\"loanTerm\",\"strategy\":{\"allowNull\":false,\"defaultValue\":0,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"INTEGER\"},\"strategyNodeList\":[]},{\"nodeKey\":\"loanAmount\",\"strategy\":{\"allowNull\":false,\"defaultValue\":0,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"LONG\"},\"strategyNodeList\":[]},{\"nodeKey\":\"paymentDate\",\"strategy\":{\"allowNull\":false,\"defaultValue\":-28800000,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":1861891200000,\"minLength\":-28800000,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"DATE\"},\"strategyNodeList\":[]},{\"nodeKey\":\"repayTerm\",\"strategy\":{\"allowNull\":false,\"defaultValue\":0,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"INTEGER\"},\"strategyNodeList\":[]},{\"nodeKey\":\"repayDate\",\"strategy\":{\"allowNull\":false,\"defaultValue\":-28800000,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":1861891200000,\"minLength\":-28800000,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"DATE\"},\"strategyNodeList\":[]},{\"nodeKey\":\"repayTotal\",\"strategy\":{\"allowNull\":false,\"defaultValue\":0,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"LONG\"},\"strategyNodeList\":[]},{\"nodeKey\":\"repayPrincipal\",\"strategy\":{\"allowNull\":false,\"defaultValue\":0,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"LONG\"},\"strategyNodeList\":[]},{\"nodeKey\":\"repayFee\",\"strategy\":{\"allowNull\":false,\"defaultValue\":0,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"LONG\"},\"strategyNodeList\":[]},{\"nodeKey\":\"notRepayPrincipal\",\"strategy\":{\"allowNull\":false,\"defaultValue\":0,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"LONG\"},\"strategyNodeList\":[]}]}]},{\"nodeKey\":\"regressFlag\",\"strategy\":{\"allowNull\":false,\"defaultValue\":0,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"INTEGER\"},\"strategyNodeList\":[]}]},{\"nodeKey\":\"java.lang.Integer\",\"strategy\":{\"allowNull\":false,\"defaultValue\":0,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"INTEGER\"},\"strategyNodeList\":[]}]}";


    @Resource
    private ValidHandler validHandler;


    @Around(value = "@annotation(holmes)")
    public Object around(ProceedingJoinPoint joinPoint, Holmes holmes) throws Throwable {

        MethodSignature methodSignature = (MethodSignature) joinPoint.getSignature();
        Method method = methodSignature.getMethod();
        if (AnnotationUtils.findAnnotation(method, Holmes.class) == null) {
            return joinPoint.proceed();
        }


        // 校验策略 key TODO 获取 规则
        String strategyKey = holmes.strategyKey();
        String channelExpression = holmes.channelExpression();
        String channelId = SpElUtil.parse(channelExpression, method, joinPoint.getArgs());

        StrategyNode rootStrategyNode = JSON.parseObject(strategy, StrategyNode.class);


        List<StrategyNode> strategyNodeList = rootStrategyNode.getStrategyNodeList();
        Map<String, StrategyNode> stringStrategyNodeMap = Maps.uniqueIndex(strategyNodeList, StrategyNode::getNodeKey);

        List<Object> argumentList = getArguments(joinPoint.getArgs());

        for (Object obj : argumentList) {
            Class<?> clazz = obj.getClass();

            StrategyNode strategyNode = stringStrategyNodeMap.get(clazz.getName());

            ValueType valueType = ValueType.getInstance(clazz);

            validHandler.valid(valueType, obj, strategyNode);
        }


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
