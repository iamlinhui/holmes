package com.dshamc.holmes.core.executor;

import com.dshamc.holmes.core.pojo.Strategy;
import com.dshamc.holmes.core.pojo.StrategyNode;
import com.dshamc.holmes.core.pojo.ValidateResult;
import com.dshamc.holmes.core.pojo.ValueType;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.lang.reflect.AccessibleObject;
import java.util.Set;

@Component
public class EnumValidExecutor extends AbstractValidExecutor {


    @Override
    public void valid(Object param, StrategyNode strategyNode, ValidateResult validateResult) {

        if (super.preValid(param, strategyNode, validateResult)) {
            return;
        }

        Set<String> enumStrategyList = strategyNode.getStrategy().getEnumStrategyList();

        if (!CollectionUtils.isEmpty(enumStrategyList)) {
            validateResult.isTrueError(
                    enumStrategyList.contains(param.toString()),
                    String.format("%s参数值[%s]枚举值不合法", strategyNode.getNodeKey(), param)
            );
        }


    }

    @Override
    ValueType getValueType() {
        return ValueType.ENUM;
    }

    @Override
    public StrategyNode initStrategyNode(String strategyKey, Class<?> type, AccessibleObject accessibleObject) {
        Strategy strategy = new Strategy();
        strategy.setOpen(Boolean.TRUE);
        strategy.setValueType(getValueType());
        strategy.setDescription(StringUtils.EMPTY);
        strategy.setEnumStrategyList(Sets.newHashSet());
        strategy.setAllowNull(Boolean.FALSE);

        StrategyNode strategyNode = new StrategyNode();
        strategyNode.setNodeKey(strategyKey);
        strategyNode.setStrategy(strategy);

        return strategyNode;
    }
}
