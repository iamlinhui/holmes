package cn.promptness.holmes.core.utils;

import org.springframework.context.expression.MethodBasedEvaluationContext;
import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.core.ParameterNameDiscoverer;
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
    private static final SpelExpressionParser SP_EL_EXPRESSION_PARSER = new SpelExpressionParser();

    /**
     * 获取被拦截方法参数名列表(使用Spring支持类库)
     */
    private static final ParameterNameDiscoverer DISCOVERER = new DefaultParameterNameDiscoverer();

    public static <T> T parse(Object rootObject, String spEl, Method method, Object[] args, Class<T> clazz) {
        String[] paraNameArr = DISCOVERER.getParameterNames(method);
        StandardEvaluationContext context = new MethodBasedEvaluationContext(rootObject, method, args, DISCOVERER);
        if (paraNameArr != null) {
            for (int i = 0; i < paraNameArr.length; i++) {
                context.setVariable(paraNameArr[i], args[i]);
            }
        }
        return SP_EL_EXPRESSION_PARSER.parseExpression(spEl).getValue(context, clazz);
    }

    public static <T> T parse(String spEl, Method method, Object[] args, Class<T> clazz) {
        return parse(spEl, method, null, args, clazz);
    }

    public static <T> T parse(String spEl, Map<String, Object> param, Class<T> clazz) {
        return parse(spEl, null, param, null, clazz);
    }

    public static <T> T parse(String spEl, Method method, Map<String, Object> param, Object[] args, Class<T> clazz) {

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
        return SP_EL_EXPRESSION_PARSER.parseExpression(spEl).getValue(context, clazz);
    }

    private SpElUtil() {
        super();
    }

}
