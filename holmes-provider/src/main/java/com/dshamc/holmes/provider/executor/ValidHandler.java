package com.dshamc.holmes.provider.executor;

import com.dshamc.holmes.Strategy;
import com.dshamc.holmes.StrategyNode;
import com.dshamc.holmes.ValueType;
import com.google.common.collect.Maps;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

import java.lang.reflect.AccessibleObject;
import java.util.Map;

@Component
public class ValidHandler {


    private Map<ValueType, AbstractValidExecutor> executors = Maps.newHashMap();

    public void register(ValueType valueType, AbstractValidExecutor abstractValidExecutor) {
        AbstractValidExecutor groupFlowExecutor = executors.put(valueType, abstractValidExecutor);
        Assert.isNull(groupFlowExecutor, "执行策略注册重复!!!");
    }


    public void valid(ValueType valueType, Object param, StrategyNode strategyNode) throws Exception {
        AbstractValidExecutor abstractValidExecutor = executors.get(valueType);
        abstractValidExecutor.validHandle(param, strategyNode);
    }

    public StrategyNode initStrategyNode(String strategyKey, Class<?> type, AccessibleObject accessibleObject) throws Exception {
        ValueType valueType = ValueType.getInstance(type);
        if (valueType == null) {
            return null;
        }
        AbstractValidExecutor abstractValidExecutor = executors.get(valueType);
        return abstractValidExecutor.initStrategyNode(strategyKey, type, accessibleObject);
    }
}
