package cn.promptness.holmes.core.executor;

import cn.promptness.holmes.core.pojo.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.lang.reflect.AccessibleObject;
import java.math.BigDecimal;
import java.util.Objects;

@Component
public class BigDecimalValidExecutor extends AbstractValidExecutor {


    @Override
    public void valid(Object param, StrategyNode strategyNode, ValidateResult validateResult) {

        if (super.preValid(param, strategyNode, validateResult)) {
            return;
        }

        Strategy strategy = strategyNode.getStrategy();

        BigDecimal value = (BigDecimal) param;

        if (strategy.getMinLength() != null) {
            validateResult.isTrueError(value.compareTo(BigDecimal.valueOf(strategy.getMinLength())) >= 0,
                    String.format("%s参数值[%s]最小值范围不合法！", strategyNode.getNodeKey(), value)
            );
        }

        if (strategy.getMaxLength() != null) {
            validateResult.isTrueError(value.compareTo(BigDecimal.valueOf(strategy.getMaxLength())) <= 0,
                    String.format("%s参数值[%s]最大值范围不合法！", strategyNode.getNodeKey(), value)
            );
        }

        this.alarm(param, strategyNode, validateResult);


    }

    @Override
    ValueType getValueType() {
        return ValueType.BIG_DECIMAL;
    }

    @Override
    public StrategyNode initStrategyNode(String strategyKey, Class<?> type, AccessibleObject accessibleObject) {

        Alarm alarm = new Alarm();
        alarm.setAllowNull(Boolean.FALSE);
        alarm.setEnumStrategyList(null);
        alarm.setSpElExpressionList(null);
        alarm.setOpen(Boolean.TRUE);
        alarm.setMinLength(0L);
        alarm.setMaxLength(0L);

        Strategy strategy = new Strategy();
        strategy.setOpen(Boolean.TRUE);
        strategy.setValueType(getValueType());
        strategy.setDescription(StringUtils.EMPTY);
        strategy.setDefaultValue(BigDecimal.ZERO);
        strategy.setMinLength(0L);
        strategy.setMaxLength(0L);
        strategy.setAllowNull(Boolean.FALSE);
        strategy.setAlarm(alarm);
        strategy.setEnumStrategyList(null);
        strategy.setSpElExpressionList(null);


        StrategyNode strategyNode = new StrategyNode();
        strategyNode.setNodeKey(strategyKey);
        strategyNode.setStrategy(strategy);
        strategyNode.setStrategyNodeList(null);

        return strategyNode;
    }

    @Override
    protected void alarm(Object param, StrategyNode strategyNode, ValidateResult validateResult) {

        Alarm alarm = strategyNode.getStrategy().getAlarm();

        // 告警规则未配置 或者 告警规则未打开
        if (null == alarm || Objects.equals(alarm.getOpen(), Boolean.FALSE)) {
            return;
        }

        BigDecimal value = (BigDecimal) param;

        if (alarm.getMinLength() != null) {
            validateResult.isTrueAlarm(value.compareTo(BigDecimal.valueOf(alarm.getMinLength())) >= 0,
                    String.format("%s参数值[%s]最小值范围告警！", strategyNode.getNodeKey(), value)
            );
        }

        if (alarm.getMaxLength() != null) {
            validateResult.isTrueAlarm(value.compareTo(BigDecimal.valueOf(alarm.getMaxLength())) <= 0,
                    String.format("%s参数值[%s]最大值范围告警！", strategyNode.getNodeKey(), value)
            );
        }

    }

    @Override
    protected Object getDefaultValue(Strategy strategy) {
        if (strategy.getDefaultValue() != null) {
            return new BigDecimal(strategy.getDefaultValue().toString());
        }
        return super.getDefaultValue(strategy);
    }
}
