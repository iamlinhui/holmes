package com.dshamc.holmes.provider.executor;

import com.dshamc.holmes.Strategy;
import com.dshamc.holmes.StrategyNode;
import com.dshamc.holmes.ValueType;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

import java.lang.reflect.AccessibleObject;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Objects;

@Component
public class DateValidExecutor extends AbstractValidExecutor {


    @Override
    public void validHandle(Object param, StrategyNode strategyNode) {

        // 当前节点的校验规则
        Strategy strategy = strategyNode.getStrategy();

        // 开关是否打开
        if (!Objects.equals(Boolean.TRUE, strategy.getOpen())) {
            return;
        }
        // 规则允许为空 && 参数值也是空
        if (Objects.equals(Boolean.TRUE, strategy.getAllowNull()) && Objects.isNull(param)) {
            return;
        }

        Assert.notNull(param, String.format("%s参数值为空！", strategyNode.getNodeKey()));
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
