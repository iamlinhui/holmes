package cn.promptness.holmes.core.utils;

import org.springframework.context.expression.MethodBasedEvaluationContext;
import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.core.ParameterNameDiscoverer;
import org.springframework.expression.Expression;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author lynn
 * @date 2019/11/6 14:08
 * @since v1.0.0
 */
public class SpElUtil {

    /**
     * 使用spEl进行key的解析
     */
    private static final SpelExpressionParser SP_EL_EXPRESSION_PARSER = new SpelExpressionParser();

    /**
     * 表达式解析结果缓存：表达式来自配置，数量有限，重复解析是纯浪费
     */
    private static final Map<String, Expression> EXPRESSION_CACHE = new ConcurrentHashMap<>();

    /**
     * 获取被拦截方法参数名列表(使用Spring支持类库)
     */
    private static final ParameterNameDiscoverer DISCOVERER = new DefaultParameterNameDiscoverer();

    private static Expression expression(String spEl) {
        return EXPRESSION_CACHE.computeIfAbsent(spEl, SP_EL_EXPRESSION_PARSER::parseExpression);
    }

    /**
     * 纯字面量字符串（如 'inGetBook'）直接截取，跳过SpEL解析与上下文构建
     */
    @SuppressWarnings("unchecked")
    private static <T> T literalString(String spEl, Class<T> clazz) {
        if (clazz == String.class && spEl.length() >= 2 && spEl.charAt(0) == '\'' && spEl.charAt(spEl.length() - 1) == '\'' && spEl.indexOf('\'', 1) == spEl.length() - 1) {
            return (T) spEl.substring(1, spEl.length() - 1);
        }
        return null;
    }

    public static <T> T parse(Object rootObject, String spEl, Method method, Object[] args, Class<T> clazz) {
        T literal = literalString(spEl, clazz);
        if (literal != null) {
            return literal;
        }
        String[] paraNameArr = DISCOVERER.getParameterNames(method);
        StandardEvaluationContext context = new MethodBasedEvaluationContext(rootObject, method, args, DISCOVERER);
        if (paraNameArr != null) {
            for (int i = 0; i < paraNameArr.length; i++) {
                context.setVariable(paraNameArr[i], args[i]);
            }
        }
        return expression(spEl).getValue(context, clazz);
    }

    public static <T> T parse(String spEl, Method method, Object[] args, Class<T> clazz) {
        return parse(spEl, method, null, args, clazz);
    }

    public static <T> T parse(String spEl, Map<String, Object> param, Class<T> clazz) {
        return parse(spEl, null, param, null, clazz);
    }

    public static <T> T parse(String spEl, Method method, Map<String, Object> param, Object[] args, Class<T> clazz) {

        T literal = literalString(spEl, clazz);
        if (literal != null) {
            return literal;
        }

        //上下文
        StandardEvaluationContext context = new StandardEvaluationContext();

        if (args != null && method != null) {
            String[] paraNameArr = DISCOVERER.getParameterNames(method);
            if (paraNameArr != null) {
                for (int i = 0; i < paraNameArr.length; i++) {
                    context.setVariable(paraNameArr[i], args[i]);
                }
            }
        }
        if (param != null) {
            for (Map.Entry<String, Object> entry : param.entrySet()) {
                context.setVariable(entry.getKey(), entry.getValue());
            }
        }
        return expression(spEl).getValue(context, clazz);
    }

    private SpElUtil() {
        super();
    }

}
