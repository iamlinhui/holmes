package com.dshamc.holmes.core.utils;

import org.springframework.context.expression.MethodBasedEvaluationContext;
import org.springframework.core.LocalVariableTableParameterNameDiscoverer;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;

import java.lang.reflect.Method;
import java.util.Map;

/**
 * @author lynn
 * @date 2019/11/6 14:08
 * @since v1.0.0
 */
public class SpElUtil {

    /**
     * 使用spEl进行key的解析
     */
    private static final SpelExpressionParser spelExpressionParser = new SpelExpressionParser();

    /**
     * 获取被拦截方法参数名列表(使用Spring支持类库)
     */
    private static final LocalVariableTableParameterNameDiscoverer discoverer = new LocalVariableTableParameterNameDiscoverer();

    public static <T> T parse(String spEl, Method method, Object[] args,Class<T> clazz) {
        String[] paraNameArr = discoverer.getParameterNames(method);
        //上下文
        StandardEvaluationContext context = new StandardEvaluationContext();
        //把方法参数放入上下文中
        for (int i = 0; i < paraNameArr.length; i++) {
            context.setVariable(paraNameArr[i], args[i]);
        }
        return spelExpressionParser.parseExpression(spEl).getValue(context, clazz);
    }

    public static <T> T parse(Object rootObject, String spEl, Method method, Object[] args, Class<T> clazz) {
        String[] paraNameArr = discoverer.getParameterNames(method);
        //spEl
        StandardEvaluationContext context = new MethodBasedEvaluationContext(rootObject, method, args, discoverer);
        //把方法参数放入spEl上下文中
        for (int i = 0; i < paraNameArr.length; i++) {
            context.setVariable(paraNameArr[i], args[i]);
        }
        return spelExpressionParser.parseExpression(spEl).getValue(context, clazz);
    }

    public static <T> T parse(String spEl, Map<String, Object> param, Class<T> clazz) {
        //上下文
        StandardEvaluationContext context = new StandardEvaluationContext();
        //把方法参数放入上下文中
        for (Map.Entry<String, Object> entry : param.entrySet()) {
            context.setVariable(entry.getKey(), entry.getValue());
        }
        return spelExpressionParser.parseExpression(spEl).getValue(context, clazz);
    }

    public static <T> T parse(String spEl, Method method, Map<String, Object> param, Object[] args,Class<T> clazz) {
        String[] paraNameArr = discoverer.getParameterNames(method);
        //上下文
        StandardEvaluationContext context = new StandardEvaluationContext();
        //把方法参数放入上下文中
        for (int i = 0; i < paraNameArr.length; i++) {
            context.setVariable(paraNameArr[i], args[i]);
        }
        for (Map.Entry<String, Object> entry : param.entrySet()) {
            context.setVariable(entry.getKey(), entry.getValue());
        }
        return spelExpressionParser.parseExpression(spEl).getValue(context, clazz);
    }
}
