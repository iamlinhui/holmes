package cn.promptness.holmes.core.executor;

import cn.promptness.holmes.core.pojo.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.lang.reflect.AccessibleObject;
import java.util.Objects;

@Component
public class IntegerValidExecutor extends AbstractValidExecutor {


    @Override
    public void valid(Object param, StrategyNode strategyNode, ValidateResult validateResult) {

        if (super.preValid(param, strategyNode, validateResult)) {
            return;
        }

        Strategy strategy = strategyNode.getStrategy();

        Integer value = (Integer) param;

        if (strategy.getMinLength() != null) {
            validateResult.isTrueError(value.intValue() >= strategy.getMinLength().longValue(),
                    "%s参数值[%s]最小值范围不合法！", strategyNode.getNodeKey(), value
            );
        }

        if (strategy.getMaxLength() != null) {
            validateResult.isTrueError(value.intValue() <= strategy.getMaxLength().longValue(),
                    "%s参数值[%s]最大值范围不合法！", strategyNode.getNodeKey(), value
            );
        }

        //告警范围校验
        this.alarm(param, strategyNode, validateResult);

    }

    @Override
    ValueType getValueType() {
        return ValueType.INTEGER;
    }

    @Override
    public StrategyNode initStrategyNode(String strategyKey, Class<?> type, AccessibleObject accessibleObject) {

        Alarm alarm = new Alarm();
        alarm.setOpen(Boolean.TRUE);
        alarm.setAllowNull(Boolean.FALSE);
        alarm.setEnumStrategyList(null);
        alarm.setSpElExpressionList(null);

        Strategy strategy = new Strategy();
        strategy.setOpen(Boolean.TRUE);
        strategy.setValueType(getValueType());
        strategy.setDescription(StringUtils.EMPTY);
        strategy.setAllowNull(Boolean.FALSE);
        strategy.setEnumStrategyList(null);
        strategy.setSpElExpressionList(null);
        strategy.setAlarm(alarm);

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

        Integer value = (Integer) param;

        if (alarm.getMinLength() != null) {
            validateResult.isTrueAlarm(value.intValue() >= alarm.getMinLength().longValue(),
                    "%s参数值[%s]最小值范围告警！", strategyNode.getNodeKey(), value
            );
        }

        if (alarm.getMaxLength() != null) {
            validateResult.isTrueAlarm(value.intValue() <= alarm.getMaxLength().longValue(),
                    "%s参数值[%s]最大值范围告警！", strategyNode.getNodeKey(), value
            );
        }
    }

    @Override
    protected Object getDefaultValue(Strategy strategy) {
        if (strategy.getDefaultValue() != null) {
            return Integer.valueOf(strategy.getDefaultValue().toString());
        }
        return super.getDefaultValue(strategy);
    }
}
