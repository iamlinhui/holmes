package com.dshamc.holmes.provider.executor;

import com.dshamc.holmes.provider.pojo.Strategy;
import com.dshamc.holmes.provider.pojo.StrategyNode;
import com.dshamc.holmes.provider.pojo.ValueType;
import com.dshamc.holmes.provider.utils.AssertUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.lang.reflect.AccessibleObject;
import java.util.regex.Pattern;

@Component
public class StringValidExecutor extends AbstractValidExecutor {


    @Override
    public void validHandle(Object param, StrategyNode strategyNode) {

        if (super.preValid(param, strategyNode)) {
            return;
        }

        String value = (String) param;

        Strategy strategy = strategyNode.getStrategy();

        // 正则校验
        if (StringUtils.isNoneEmpty(strategy.getPattern())) {
            boolean isMatch = Pattern.matches(strategy.getPattern(), value);
            AssertUtil.isTrue(isMatch, String.format("%s正则匹配失败", strategyNode.getNodeKey()));
        }

        // 长度校验
        AssertUtil.isTrue(
                value.length() <= strategy.getMaxLength() && value.length() >= strategy.getMinLength(),
                String.format("%s字符串长度不合法", strategyNode.getNodeKey())
        );
    }

    @Override
    ValueType getValueType() {
        return ValueType.STRING;
    }

    @Override
    public StrategyNode initStrategyNode(String strategyKey ,Class<?> type, AccessibleObject accessibleObject) {
        Strategy strategy = new Strategy();
        strategy.setOpen(Boolean.TRUE);
        strategy.setValueType(getValueType());
        strategy.setDescription(StringUtils.EMPTY);
        strategy.setDefaultValue(StringUtils.EMPTY);
        strategy.setMinLength(0L);
        strategy.setMaxLength(0L);
        strategy.setPattern(StringUtils.EMPTY);
        strategy.setAllowNull(Boolean.FALSE);

        StrategyNode strategyNode = new StrategyNode();
        strategyNode.setNodeKey(strategyKey);
        strategyNode.setStrategy(strategy);

        return strategyNode;
    }
}
