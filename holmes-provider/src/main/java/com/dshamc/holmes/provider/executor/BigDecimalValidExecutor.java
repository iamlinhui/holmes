package com.dshamc.holmes.provider.executor;

import com.dshamc.holmes.Strategy;
import com.dshamc.holmes.StrategyNode;
import com.dshamc.holmes.ValueType;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

import java.lang.reflect.AccessibleObject;
import java.lang.reflect.AnnotatedElement;
import java.math.BigDecimal;
import java.util.Objects;

@Component
public class BigDecimalValidExecutor extends AbstractValidExecutor {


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

        BigDecimal value = new BigDecimal(param.toString());

//        Assert.isTrue(value <= strategy.getMaxLength() && value >= strategy.getMinLength(),"参数值不合法");

    }

    @Override
    ValueType getValueType() {
        return ValueType.BIG_DECIMAL;
    }

    @Override
    public StrategyNode initStrategyNode(String strategyKey ,Class<?> type, AccessibleObject accessibleObject) {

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
