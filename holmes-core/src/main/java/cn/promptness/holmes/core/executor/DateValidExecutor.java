package cn.promptness.holmes.core.executor;


import cn.promptness.holmes.core.pojo.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.lang.reflect.AccessibleObject;
import java.util.Date;
import java.util.Objects;

@Component
public class DateValidExecutor extends AbstractValidExecutor {


    @Override
    public void valid(Object param, StrategyNode strategyNode, ValidateResult validateResult) {

        if (super.preValid(param, strategyNode, validateResult)) {
            return;
        }

        Date value = (Date) param;

        Strategy strategy = strategyNode.getStrategy();

        if (strategy.getMinLength() != null) {
            validateResult.isTrueError(value.getTime() >= strategy.getMinLength(),
                    String.format("%s参数值[%s]最小值范围不合法！", strategyNode.getNodeKey(), value)
            );
        }

        if (strategy.getMaxLength() != null) {
            validateResult.isTrueError(value.getTime() <= strategy.getMaxLength(),
                    String.format("%s参数值[%s]最大值范围不合法！", strategyNode.getNodeKey(), value)
            );
        }

        //告警范围校验
        this.alarm(param, strategyNode, validateResult);


    }

    @Override
    ValueType getValueType() {
        return ValueType.DATE;
    }

    @Override
    public StrategyNode initStrategyNode(String strategyKey, Class<?> type, AccessibleObject accessibleObject) {


        Alarm alarm = new Alarm();
        alarm.setAllowNull(Boolean.FALSE);
        alarm.setSpElExpressionList(null);
        alarm.setEnumStrategyList(null);
        alarm.setOpen(Boolean.TRUE);
        alarm.setMinLength(0L);
        alarm.setMaxLength(0L);


        Strategy strategy = new Strategy();
        strategy.setSpElExpressionList(null);
        strategy.setEnumStrategyList(null);
        strategy.setOpen(Boolean.TRUE);
        strategy.setValueType(getValueType());
        strategy.setDescription(StringUtils.EMPTY);
        strategy.setDefaultValue(new Date(-28800000L));
        // 1970-01-01 08:00:00
        strategy.setMinLength(0L);
        strategy.setAllowNull(Boolean.FALSE);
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

        Date value = (Date) param;

        if (alarm.getMinLength() != null) {
            validateResult.isTrueAlarm(value.getTime() >= alarm.getMinLength(),
                    String.format("%s参数值[%s]最小值范围告警！", strategyNode.getNodeKey(), value)
            );
        }

        if (alarm.getMaxLength() != null) {
            validateResult.isTrueAlarm(value.getTime() <= alarm.getMaxLength(),
                    String.format("%s参数值[%s]最大值范围告警！", strategyNode.getNodeKey(), value)
            );
        }
    }

    @Override
    protected Object getDefaultValue(Strategy strategy) {
        if (strategy.getDefaultValue() != null) {
            return new Date(Long.parseLong(strategy.getDefaultValue().toString()));
        }
        return super.getDefaultValue(strategy);
    }
}
