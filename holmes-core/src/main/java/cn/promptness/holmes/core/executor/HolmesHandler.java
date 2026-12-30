package cn.promptness.holmes.core.executor;

import cn.promptness.holmes.core.pojo.StrategyNode;
import cn.promptness.holmes.core.pojo.ValidateResult;
import cn.promptness.holmes.core.pojo.ValueType;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

import java.lang.reflect.AccessibleObject;
import java.lang.reflect.Type;
import java.util.Collection;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * 操作器
 *
 * @author lynn
 * @date 2019/11/7 15:46
 * @since v1.0.0
 */
@Component
public class HolmesHandler {


    private final Map<ValueType, AbstractValidExecutor> executors = new EnumMap<>(ValueType.class);

    /**
     * 注册校验执行器
     *
     * @param valueType             校验器类型
     * @param abstractValidExecutor 校验器对象
     * @author lynn
     * @date 2019/11/29 14:21
     * @since v1.0.0
     */
    void register(ValueType valueType, AbstractValidExecutor abstractValidExecutor) {
        AbstractValidExecutor groupFlowExecutor = executors.put(valueType, abstractValidExecutor);
        Assert.isNull(groupFlowExecutor, "执行策略注册重复!!!");
    }


    /**
     * 操作器挑选执行器校验
     *
     * @param param          当前节点的参数
     * @param strategyNode   当前节点的规则
     * @param validateResult 校验结果集
     * @author lynn
     * @date 2019/11/29 14:23
     * @since v1.0.0
     */
    public void valid(Object param, StrategyNode strategyNode, ValidateResult validateResult) throws Exception {
        if (null == strategyNode) {
            // 存在当前对象的某个属性并未配置规则 这时候为null 则跳过当前的校验
            return;
        }
        ValueType valueType = strategyNode.getStrategy().getValueType();
        AbstractValidExecutor abstractValidExecutor = executors.get(valueType);
        if (abstractValidExecutor == null) {
            throw new IllegalArgumentException(String.format("获取%s类型校验器为空", valueType));
        }
        // 参数校验  告警校验由参数校验拉起调用
        abstractValidExecutor.valid(param, strategyNode, validateResult);
    }

    /**
     * @param strategyKey      当前节点规则的key
     * @param accessibleObject 当前节点对象
     * @param type             当前节点对象的类型
     * @return 规则
     * @author lynn
     * @date 2019/11/29 14:25
     * @since v1.0.0
     */
    public StrategyNode initStrategyNode(String strategyKey, Class<?> type, AccessibleObject accessibleObject) throws Exception {
        return initStrategyNode(strategyKey, type, type, accessibleObject);
    }

    /**
     * 生成规则骨架（携带声明处泛型）
     * <p>
     * 未注册到 {@link ValueType} 的业务 POJO 按 DOMAIN 递归展开；
     * 不支持的类型（Map / Object / void 等）返回 null，由调用方跳过；
     * 循环引用（如 TreeNode.children）在递归路径上截断，避免栈溢出。
     */
    public StrategyNode initStrategyNode(String strategyKey, Class<?> type, Type genericType, AccessibleObject accessibleObject) throws Exception {
        if (type == null || type == void.class || type == Void.class) {
            return null;
        }
        ValueType valueType = ValueType.getInstance(type);
        if (valueType == null) {
            if (!isDomainCandidate(type)) {
                return null;
            }
            valueType = ValueType.DOMAIN;
        }

        boolean owner = VISITING.get() == null;
        if (owner) {
            VISITING.set(new HashSet<>());
        }
        Set<Class<?>> visiting = VISITING.get();
        boolean container = valueType == ValueType.DOMAIN || valueType == ValueType.ARRAY;
        try {
            if (container && !visiting.add(type)) {
                return null;
            }
            AbstractValidExecutor abstractValidExecutor = executors.get(valueType);
            Assert.notNull(abstractValidExecutor, String.format("获取%s类型初始化生成规则器为空", valueType));
            return abstractValidExecutor.initStrategyNode(strategyKey, type, genericType, accessibleObject);
        } finally {
            if (container) {
                visiting.remove(type);
            }
            if (owner) {
                VISITING.remove();
            }
        }
    }

    private static final ThreadLocal<Set<Class<?>>> VISITING = new ThreadLocal<>();

    private static boolean isDomainCandidate(Class<?> type) {
        if (type.isPrimitive() || type == Object.class
                || Map.class.isAssignableFrom(type) || Collection.class.isAssignableFrom(type)
                || type == CharSequence.class || type == Number.class) {
            return false;
        }
        String name = type.getName();
        return !name.startsWith("java.") && !name.startsWith("javax.")
                && !name.startsWith("sun.") && !name.startsWith("jdk.");
    }
}
