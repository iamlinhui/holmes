package cn.promptness.holmes.core.executor;

import cn.promptness.holmes.core.pojo.StrategyNode;
import cn.promptness.holmes.core.pojo.ValidateResult;
import cn.promptness.holmes.core.pojo.ValueType;
import com.google.common.collect.Maps;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

import java.lang.reflect.AccessibleObject;
import java.util.Map;

/**
 * 操作器
 *
 * @author lynn
 * @date 2019/11/7 15:46
 * @since v1.0.0
 */
@Component
public class HolmesHandler {


    private Map<ValueType, AbstractValidExecutor> executors = Maps.newHashMap();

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
        AbstractValidExecutor abstractValidExecutor = executors.get(strategyNode.getStrategy().getValueType());
        Assert.notNull(abstractValidExecutor, String.format("获取%s类型校验器为空", strategyNode.getStrategy().getValueType()));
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
        ValueType valueType = ValueType.getInstance(type);
        if (valueType == null) {
            return null;
        }
        AbstractValidExecutor abstractValidExecutor = executors.get(valueType);
        Assert.notNull(abstractValidExecutor, String.format("获取%s类型初始化生成规则器为空", valueType));
        return abstractValidExecutor.initStrategyNode(strategyKey, type, accessibleObject);
    }
}
