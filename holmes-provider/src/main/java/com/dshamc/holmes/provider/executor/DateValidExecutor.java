package com.dshamc.holmes.provider.executor;


import com.dshamc.holmes.ValidateResult;
import com.dshamc.holmes.provider.pojo.Strategy;
import com.dshamc.holmes.provider.pojo.StrategyNode;
import com.dshamc.holmes.provider.pojo.ValueType;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.lang.reflect.AccessibleObject;
import java.util.Date;

@Component
public class DateValidExecutor extends AbstractValidExecutor {


    @Override
    public void valid(Object param, StrategyNode strategyNode, ValidateResult validateResult) {

        if (super.preValid(param, strategyNode, validateResult)) {
            return;
        }

        Date value = (Date) param;

        Strategy strategy = strategyNode.getStrategy();
        validateResult.isTrueError(
                value.getTime() >= strategy.getMinLength() && value.getTime() <= strategy.getMaxLength(),
                String.format("%s参数值[%s]时间范围不合法", strategyNode.getNodeKey(), param)
        );


    }

    @Override
    ValueType getValueType() {
        return ValueType.DATE;
    }

    @Override
    public StrategyNode initStrategyNode(String strategyKey, Class<?> type, AccessibleObject accessibleObject) {


        Strategy strategy = new Strategy();
        strategy.setOpen(Boolean.TRUE);
        strategy.setValueType(getValueType());
        strategy.setDescription(StringUtils.EMPTY);
        strategy.setDefaultValue(new Date(-28800000L));
        // 1970-01-01 08:00:00
        strategy.setMinLength(0L);
        // 2029-01-01 00:00:00
        strategy.setMaxLength(1861891200000L);
        strategy.setAllowNull(Boolean.FALSE);


        StrategyNode strategyNode = new StrategyNode();
        strategyNode.setNodeKey(strategyKey);
        strategyNode.setStrategy(strategy);


        return strategyNode;
    }
}
