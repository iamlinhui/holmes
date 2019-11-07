package com.dshamc.holmes.provider.executor;

import com.dshamc.holmes.provider.pojo.Strategy;
import com.dshamc.holmes.provider.pojo.StrategyNode;
import com.dshamc.holmes.provider.pojo.ValueType;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

import java.lang.reflect.AccessibleObject;
import java.lang.reflect.AnnotatedElement;
import java.util.Objects;

@Component
public class BooleanValidExecutor extends AbstractValidExecutor {


    @Override
    public void validHandle(Object param, StrategyNode strategyNode) {

        if (super.preValid(param, strategyNode)) {
            return;
        }

    }

    @Override
    ValueType getValueType() {
        return ValueType.BOOLEAN;
    }

    @Override
    public StrategyNode initStrategyNode(String strategyKey , Class<?> type, AccessibleObject accessibleObject) {

        Strategy strategy = new Strategy();
        strategy.setOpen(Boolean.TRUE);
        strategy.setValueType(getValueType());
        strategy.setDescription(StringUtils.EMPTY);
        strategy.setDefaultValue(Boolean.FALSE);
        strategy.setAllowNull(Boolean.FALSE);


        StrategyNode strategyNode = new StrategyNode();
        strategyNode.setNodeKey(strategyKey);
        strategyNode.setStrategy(strategy);

        return strategyNode;
    }
}
