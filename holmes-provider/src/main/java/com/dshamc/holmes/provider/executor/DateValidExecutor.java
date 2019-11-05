package com.dshamc.holmes.provider.executor;

import com.dshamc.holmes.Strategy;
import com.dshamc.holmes.StrategyNode;
import com.dshamc.holmes.ValueType;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.lang.reflect.AccessibleObject;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

@Component
public class DateValidExecutor extends AbstractValidExecutor {


    @Override
    public Object validHandle(Object o, Strategy strategy) {
        return null;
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
        // 1970-01-01 00:00:00
        strategy.setMinLength(-28800000L);
        // 2029-01-01 00:00:00
        strategy.setMaxLength(1861891200000L);
        strategy.setAllowNull(Boolean.FALSE);


        StrategyNode strategyNode = new StrategyNode();
        strategyNode.setNodeKey(strategyKey);
        strategyNode.setStrategy(strategy);


        return strategyNode;
    }
}
