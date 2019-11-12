package com.dshamc.holmes.core.executor;

import com.dshamc.holmes.core.pojo.ValidateResult;
import com.dshamc.holmes.core.pojo.StrategyNode;
import com.dshamc.holmes.core.pojo.ValueType;
import com.google.common.collect.Maps;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

import java.lang.reflect.AccessibleObject;
import java.util.Map;
import java.util.Objects;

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

    void register(ValueType valueType, AbstractValidExecutor abstractValidExecutor) {
        AbstractValidExecutor groupFlowExecutor = executors.put(valueType, abstractValidExecutor);
        Assert.isNull(groupFlowExecutor, "执行策略注册重复!!!");
    }


    public void valid(Object param, StrategyNode strategyNode, ValidateResult validateResult) throws Exception {
        if (Objects.isNull(strategyNode)) {
            return;
        }
        AbstractValidExecutor abstractValidExecutor = executors.get(strategyNode.getStrategy().getValueType());
        Assert.notNull(abstractValidExecutor, String.format("获取%s类型校验器为空", strategyNode.getStrategy().getValueType()));
        abstractValidExecutor.valid(param, strategyNode, validateResult);
    }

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
