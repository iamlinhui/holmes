package com.dshamc.holmes.provider.executor;

import com.dshamc.holmes.Strategy;
import com.dshamc.holmes.StrategyNode;
import com.dshamc.holmes.ValueType;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

@Component
public class BigDecimalValidExecutor extends AbstractValidExecutor {


    @Override
    public Object validHandle(Object o, Strategy strategy) {
        return null;
    }

    @Override
    ValueType getValueType() {
        return ValueType.BIG_DECIMAL;
    }

    @Override
    public StrategyNode initStrategyNode(Class<?> type) throws Exception {
        Strategy strategy = new Strategy();
        strategy.setOpen(Boolean.TRUE);
        strategy.setValueType(getValueType());
        strategy.setDescription(StringUtils.EMPTY);
        strategy.setDefaultValue(Boolean.FALSE);
        strategy.setEnumStrategyList(Lists.newArrayList());
        strategy.setMinLength(0);
        strategy.setMaxLength(0);
        strategy.setPattern(StringUtils.EMPTY);
        strategy.setAllowNull(Boolean.FALSE);
        strategy.setSpElExpressionList(Lists.newArrayList());



        StrategyNode strategyNode = new StrategyNode();
        strategyNode.setNodeKey(type.getName());
        strategyNode.setStrategy(strategy);
        strategyNode.setStrategyNodeList(Lists.newArrayList());


        return strategyNode;
    }
}
