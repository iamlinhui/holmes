package com.dshamc.holmes.provider.executor;

import com.dshamc.holmes.ValidateResult;
import com.dshamc.holmes.provider.pojo.Strategy;
import com.dshamc.holmes.provider.pojo.StrategyNode;
import com.dshamc.holmes.provider.pojo.ValueType;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.lang.reflect.AccessibleObject;
import java.util.regex.Pattern;

@Component
public class StringValidExecutor extends AbstractValidExecutor {


    @Override
    public void valid(Object param, StrategyNode strategyNode, ValidateResult validateResult) {

        if (super.preValid(param, strategyNode, validateResult)) {
            return;
        }

        String value = (String) param;

        Strategy strategy = strategyNode.getStrategy();

        // 正则校验
        if (StringUtils.isNoneEmpty(strategy.getPattern())) {
            boolean isMatch = Pattern.matches(strategy.getPattern(), value);
            validateResult.isTrueError(isMatch, String.format("%s参数值[%s]正则匹配失败", strategyNode.getNodeKey(), param));
        }

        // 长度校验
        validateResult.isTrueError(
                value.length() <= strategy.getMaxLength() && value.length() >= strategy.getMinLength(),
                String.format("%s参数值[%s]字符串长度不合法", strategyNode.getNodeKey(), param)
        );
    }

    @Override
    ValueType getValueType() {
        return ValueType.STRING;
    }

    @Override
    public StrategyNode initStrategyNode(String strategyKey, Class<?> type, AccessibleObject accessibleObject) {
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
