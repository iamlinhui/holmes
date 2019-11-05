package com.dshamc.holmes.provider.executor;

import com.dshamc.holmes.Strategy;
import com.dshamc.holmes.StrategyNode;
import com.dshamc.holmes.ValueType;
import com.dshamc.holmes.provider.executor.AbstractValidExecutor;
import com.google.common.collect.Maps;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

import java.util.Map;

@Component
public class ValidHandler {


    private Map<ValueType, AbstractValidExecutor> executors = Maps.newHashMap();

    public void register(ValueType valueType, AbstractValidExecutor abstractValidExecutor) {
        AbstractValidExecutor groupFlowExecutor = executors.put(valueType, abstractValidExecutor);
        Assert.isNull(groupFlowExecutor, "");
    }


    public Object valid(ValueType valueType, Object param, Strategy strategy) {
        AbstractValidExecutor abstractValidExecutor = executors.get(valueType);
        return abstractValidExecutor.validHandle(param, strategy);
    }

    public StrategyNode initStrategyNode(Class<?> type) throws Exception {
        ValueType valueType = ValueType.getInstance(type);
        if (valueType == null) {
            return null;
        }
        AbstractValidExecutor abstractValidExecutor = executors.get(valueType);
        return abstractValidExecutor.initStrategyNode(type);
    }
}
