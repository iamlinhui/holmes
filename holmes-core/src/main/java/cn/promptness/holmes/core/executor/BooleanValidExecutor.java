package cn.promptness.holmes.core.executor;

import cn.promptness.holmes.core.pojo.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.lang.reflect.AccessibleObject;
import java.util.Objects;
import java.util.Set;

@Component
public class BooleanValidExecutor extends AbstractValidExecutor {


    @Override
    public void valid(Object param, StrategyNode strategyNode, ValidateResult validateResult) {

        if (super.preValid(param, strategyNode, validateResult)) {
            return;
        }

        this.alarm(param, strategyNode, validateResult);

    }

    @Override
    ValueType getValueType() {
        return ValueType.BOOLEAN;
    }

    @Override
    public StrategyNode initStrategyNode(String strategyKey, Class<?> type, AccessibleObject accessibleObject) {

        Alarm alarm = new Alarm();
        alarm.setAllowNull(Boolean.FALSE);
        alarm.setSpElExpressionList(null);
        alarm.setEnumStrategyList(null);
        alarm.setOpen(Boolean.TRUE);

        Strategy strategy = new Strategy();
        strategy.setEnumStrategyList(null);
        strategy.setSpElExpressionList(null);
        strategy.setOpen(Boolean.TRUE);
        strategy.setValueType(getValueType());
        strategy.setDescription(StringUtils.EMPTY);
        strategy.setDefaultValue(Boolean.FALSE);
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

        // 告警规则未配置 活着 告警规则未打开
        if (null == alarm || Objects.equals(alarm.getOpen(), Boolean.FALSE)) {
            return;
        }

        Set<String> enumStrategyList = alarm.getEnumStrategyList();

        if (!CollectionUtils.isEmpty(enumStrategyList)) {
            // fix 存在 "False" 的 情况 后续优化
            validateResult.isTrueAlarm(
                    enumStrategyList.contains(param.toString().toLowerCase()),
                    String.format("%s参数值[%s]告警", strategyNode.getNodeKey(), param)
            );
        }

    }


    @Override
    protected Object getDefaultValue(Strategy strategy) {
        if (strategy.getDefaultValue() != null) {
            return Boolean.valueOf(strategy.getDefaultValue().toString());
        }
        return super.getDefaultValue(strategy);
    }
}
