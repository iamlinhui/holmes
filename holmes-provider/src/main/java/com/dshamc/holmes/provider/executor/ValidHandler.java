package com.dshamc.holmes.provider.executor;

import com.dshamc.holmes.provider.pojo.StrategyNode;
import com.dshamc.holmes.ValidateResult;
import com.dshamc.holmes.provider.pojo.ValueType;
import com.dshamc.holmes.provider.utils.AssertUtil;
import com.google.common.collect.Maps;
import org.springframework.stereotype.Component;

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
public class ValidHandler {


    private Map<ValueType, AbstractValidExecutor> executors = Maps.newHashMap();

    void register(ValueType valueType, AbstractValidExecutor abstractValidExecutor) {
        AbstractValidExecutor groupFlowExecutor = executors.put(valueType, abstractValidExecutor);
        AssertUtil.isNull(groupFlowExecutor, "执行策略注册重复!!!");
    }


    public void valid(Object param, StrategyNode strategyNode, ValidateResult validateResult) throws Exception {
        AbstractValidExecutor abstractValidExecutor = executors.get(strategyNode.getStrategy().getValueType());
        AssertUtil.notNull(abstractValidExecutor, String.format("获取%s类型校验器为空", strategyNode.getStrategy().getValueType()));
        abstractValidExecutor.valid(param, strategyNode, validateResult);
    }

    public StrategyNode initStrategyNode(String strategyKey, Class<?> type, AccessibleObject accessibleObject) throws Exception {
        ValueType valueType = ValueType.getInstance(type);
        if (valueType == null) {
            return null;
        }
        AbstractValidExecutor abstractValidExecutor = executors.get(valueType);
        AssertUtil.notNull(abstractValidExecutor, String.format("获取%s类型初始化生成规则器为空", valueType));
        return abstractValidExecutor.initStrategyNode(strategyKey, type, accessibleObject);
    }
}
