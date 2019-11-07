package com.dshamc.holmes.provider.executor;

import com.dshamc.holmes.provider.pojo.Strategy;
import com.dshamc.holmes.provider.pojo.StrategyNode;
import com.dshamc.holmes.provider.pojo.ValueType;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;
import org.springframework.util.CollectionUtils;

import java.lang.reflect.AccessibleObject;
import java.util.List;

@Component
public class EnumValidExecutor extends AbstractValidExecutor {


    @Override
    public void validHandle(Object param, StrategyNode strategyNode) {

        if (super.preValid(param, strategyNode)) {
            return;
        }

        List<String> enumStrategyList = strategyNode.getStrategy().getEnumStrategyList();

        if (!CollectionUtils.isEmpty(enumStrategyList)) {
            Assert.isTrue(enumStrategyList.contains(param.toString()), String.format("%s枚举值不合法", strategyNode.getNodeKey()));
        }


    }

    @Override
    ValueType getValueType() {
        return ValueType.ENUM;
    }

    @Override
    public StrategyNode initStrategyNode(String strategyKey ,Class<?> type, AccessibleObject accessibleObject) {
        Strategy strategy = new Strategy();
        strategy.setOpen(Boolean.TRUE);
        strategy.setValueType(getValueType());
        strategy.setDescription(StringUtils.EMPTY);
        strategy.setEnumStrategyList(Lists.newArrayList());
        strategy.setAllowNull(Boolean.FALSE);

        StrategyNode strategyNode = new StrategyNode();
        strategyNode.setNodeKey(strategyKey);
        strategyNode.setStrategy(strategy);

        return strategyNode;
    }
}
