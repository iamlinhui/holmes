package com.dshamc.holmes.provider.executor;

import com.dshamc.holmes.ValidateResult;
import com.dshamc.holmes.provider.pojo.Strategy;
import com.dshamc.holmes.provider.pojo.StrategyNode;
import com.dshamc.holmes.provider.pojo.ValueType;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.lang.reflect.AccessibleObject;

@Component
public class DoubleValidExecutor extends AbstractValidExecutor {


    @Override
    public void valid(Object param, StrategyNode strategyNode, ValidateResult validateResult) {
        if (super.preValid(param, strategyNode, validateResult)) {
            return;
        }

        Strategy strategy = strategyNode.getStrategy();

        Double value = (Double) param;
        validateResult.isTrueError(
                value <= strategy.getMaxLength() && value >= strategy.getMinLength(),
                String.format("%s参数值[%s]有效范围不合法！", strategyNode.getNodeKey(), param)
        );


    }

    @Override
    ValueType getValueType() {
        return ValueType.DOUBLE;
    }

    @Override
    public StrategyNode initStrategyNode(String strategyKey, Class<?> type, AccessibleObject accessibleObject) {
        Strategy strategy = new Strategy();
        strategy.setOpen(Boolean.TRUE);
        strategy.setValueType(getValueType());
        strategy.setDescription(StringUtils.EMPTY);
        strategy.setDefaultValue(0);
        strategy.setMinLength(0L);
        strategy.setMaxLength(0L);
        strategy.setAllowNull(Boolean.FALSE);

        StrategyNode strategyNode = new StrategyNode();
        strategyNode.setNodeKey(strategyKey);
        strategyNode.setStrategy(strategy);
        strategyNode.setStrategyNodeList(Lists.newArrayList());


        return strategyNode;
    }
}
