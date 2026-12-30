package cn.promptness.holmes.core.executor;

import cn.promptness.holmes.core.pojo.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.lang.reflect.AccessibleObject;
import java.util.LinkedHashSet;
import java.util.Objects;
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
                    "%s参数值[%s]枚举值不合法", strategyNode.getNodeKey(), param
            );
        }

        //告警范围校验
        this.alarm(param, strategyNode, validateResult);


    }

    @Override
    ValueType getValueType() {
        return ValueType.ENUM;
    }

    @Override
    public StrategyNode initStrategyNode(String strategyKey, Class<?> type, AccessibleObject accessibleObject) {

        Alarm alarm = new Alarm();
        alarm.setOpen(Boolean.TRUE);
        alarm.setAllowNull(Boolean.FALSE);
        alarm.setSpElExpressionList(null);

        Strategy strategy = new Strategy();
        strategy.setOpen(Boolean.TRUE);
        strategy.setValueType(getValueType());
        strategy.setDescription(StringUtils.EMPTY);
        strategy.setAllowNull(Boolean.FALSE);
        strategy.setSpElExpressionList(null);

        // 直接取枚举常量作为合法值集合
        Object[] constants = type.getEnumConstants();
        if (constants != null) {
            Set<String> names = new LinkedHashSet<>();
            for (Object constant : constants) {
                names.add(((Enum<?>) constant).name());
            }
            strategy.setEnumStrategyList(names);
        }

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

        Set<String> enumStrategyList = alarm.getEnumStrategyList();

        if (!CollectionUtils.isEmpty(enumStrategyList)) {
            validateResult.isTrueAlarm(
                    enumStrategyList.contains(param.toString()),
                    "%s参数值[%s]枚举值告警", strategyNode.getNodeKey(), param
            );
        }
    }
}
