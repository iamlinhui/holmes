package com.dshamc.holmes.core.executor;

import com.dshamc.holmes.core.pojo.Strategy;
import com.dshamc.holmes.core.pojo.StrategyNode;
import com.dshamc.holmes.core.pojo.ValidateResult;
import com.dshamc.holmes.core.pojo.ValueType;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.lang.reflect.AccessibleObject;

@Component
public class BooleanValidExecutor extends AbstractValidExecutor {


    @Override
    public void valid(Object param, StrategyNode strategyNode, ValidateResult validateResult) {

        if (super.preValid(param, strategyNode, validateResult)) {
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
