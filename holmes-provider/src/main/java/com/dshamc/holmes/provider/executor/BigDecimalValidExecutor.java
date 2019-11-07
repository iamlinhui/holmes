package com.dshamc.holmes.provider.executor;

import com.dshamc.holmes.provider.pojo.Strategy;
import com.dshamc.holmes.provider.pojo.StrategyNode;
import com.dshamc.holmes.provider.pojo.ValueType;
import com.dshamc.holmes.provider.utils.AssertUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.lang.reflect.AccessibleObject;
import java.math.BigDecimal;

@Component
public class BigDecimalValidExecutor extends AbstractValidExecutor {


    @Override
    public void validHandle(Object param, StrategyNode strategyNode) {

        if (super.preValid(param, strategyNode)) {
            return;
        }

        Strategy strategy = strategyNode.getStrategy();

        BigDecimal value = (BigDecimal) param;

        AssertUtil.isTrue(value.compareTo(BigDecimal.valueOf(strategy.getMinLength())) >= 0 &&
                        value.compareTo(BigDecimal.valueOf(strategy.getMaxLength())) <= 0,
                String.format("%s参数值[%s]有效范围不合法！", strategyNode.getNodeKey(), param));


    }

    @Override
    ValueType getValueType() {
        return ValueType.BIG_DECIMAL;
    }

    @Override
    public StrategyNode initStrategyNode(String strategyKey, Class<?> type, AccessibleObject accessibleObject) {

        Strategy strategy = new Strategy();
        strategy.setOpen(Boolean.TRUE);
        strategy.setValueType(getValueType());
        strategy.setDescription(StringUtils.EMPTY);
        strategy.setDefaultValue(BigDecimal.ZERO);
        strategy.setMinLength(0L);
        strategy.setMaxLength(0L);
        strategy.setAllowNull(Boolean.FALSE);


        StrategyNode strategyNode = new StrategyNode();
        strategyNode.setNodeKey(strategyKey);
        strategyNode.setStrategy(strategy);

        return strategyNode;
    }
}
