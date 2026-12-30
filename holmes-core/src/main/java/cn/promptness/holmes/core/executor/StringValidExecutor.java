package cn.promptness.holmes.core.executor;

import cn.promptness.holmes.core.pojo.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.lang.reflect.AccessibleObject;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

@Component
public class StringValidExecutor extends AbstractValidExecutor {

    private static final Map<String, Pattern> PATTERN_CACHE = new ConcurrentHashMap<>();

    private static boolean matches(String regex, String value) {
        return PATTERN_CACHE.computeIfAbsent(regex, Pattern::compile).matcher(value).matches();
    }

    @Override
    public void valid(Object param, StrategyNode strategyNode, ValidateResult validateResult) {

        if (super.preValid(param, strategyNode, validateResult)) {
            return;
        }

        String value = (String) param;

        Strategy strategy = strategyNode.getStrategy();

        // 正则校验
        if (StringUtils.isNoneEmpty(strategy.getPattern())) {
            boolean isMatch = matches(strategy.getPattern(), value);
            validateResult.isTrueError(isMatch, "%s参数值[%s]正则匹配失败", strategyNode.getNodeKey(), param);
        }

        // 长度校验
        if (strategy.getMinLength() != null) {
            validateResult.isTrueError(value.length() >= strategy.getMinLength(),
                    "%s参数值[%s]字符串最小长度不合法", strategyNode.getNodeKey(), param
            );
        }

        if (strategy.getMaxLength() != null) {
            validateResult.isTrueError(value.length() <= strategy.getMaxLength(),
                    "%s参数值[%s]字符串最大长度不合法", strategyNode.getNodeKey(), param
            );
        }

        //告警范围校验
        this.alarm(param, strategyNode, validateResult);
    }

    @Override
    ValueType getValueType() {
        return ValueType.STRING;
    }

    @Override
    public StrategyNode initStrategyNode(String strategyKey, Class<?> type, AccessibleObject accessibleObject) {

        Alarm alarm = new Alarm();
        alarm.setOpen(Boolean.TRUE);
        alarm.setAllowNull(Boolean.FALSE);
        alarm.setEnumStrategyList(null);

        Strategy strategy = new Strategy();
        strategy.setOpen(Boolean.TRUE);
        strategy.setValueType(getValueType());
        strategy.setDescription(StringUtils.EMPTY);
        strategy.setAllowNull(Boolean.FALSE);
        strategy.setEnumStrategyList(null);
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

        String value = (String) param;

        // 正则校验
        if (StringUtils.isNoneEmpty(alarm.getPattern())) {
            boolean isMatch = matches(alarm.getPattern(), value);
            validateResult.isTrueAlarm(isMatch, "%s参数值[%s]正则匹配告警", strategyNode.getNodeKey(), param);
        }

        // 长度校验
        if (alarm.getMinLength() != null) {
            validateResult.isTrueAlarm(value.length() >= alarm.getMinLength(),
                    "%s参数值[%s]字符串最小长度告警", strategyNode.getNodeKey(), param
            );
        }

        if (alarm.getMaxLength() != null) {
            validateResult.isTrueAlarm(value.length() <= alarm.getMaxLength(),
                    "%s参数值[%s]字符串最大长度告警", strategyNode.getNodeKey(), param
            );
        }
    }
}
