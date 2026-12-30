package cn.promptness.holmes.core.pojo;

import com.google.common.collect.Sets;
import lombok.Data;
import org.springframework.util.CollectionUtils;

import java.util.Set;

/**
 * 校验结果
 *
 * @author lynn
 * @date 2019/11/8 14:26
 * @since v1.0.0
 */
@Data
public class ValidateResult {

    /**
     * 校验错误信息
     */
    private Set<String> errorList = Sets.newHashSet();


    /**
     * 校验告警信息
     */
    private Set<String> alarmList = Sets.newHashSet();

    public static ValidateResult getInstance() {
        return new ValidateResult();
    }

    /**
     * 是否校验通过
     *
     * @author lynn
     * @date 2019/11/8 14:24
     * @since v1.0.0
     */
    public boolean isValid() {
        return CollectionUtils.isEmpty(errorList);
    }

    /**
     * 是否告警
     *
     * @author lynn
     * @date 2019/12/9 10:14
     * @since v1.0.0
     */
    public boolean isAlarm() {
        return !CollectionUtils.isEmpty(alarmList);
    }


    public void isTrueError(boolean validate, String message) {
        if (!validate) {
            errorList.add(message);
        }
    }

    public void isTrueAlarm(boolean validate, String message) {
        if (!validate) {
            alarmList.add(message);
        }
    }

    public void notNullError(Object validate, String message) {
        if (null == validate) {
            errorList.add(message);
        }
    }

    public void notNullAlarm(Object validate, String message) {
        if (null == validate) {
            alarmList.add(message);
        }
    }

    /**
     * 失败时才格式化消息，避免校验通过路径上的无谓字符串拼接
     */
    public void isTrueError(boolean validate, String messageFormat, Object... args) {
        if (!validate) {
            errorList.add(String.format(messageFormat, args));
        }
    }

    public void isTrueAlarm(boolean validate, String messageFormat, Object... args) {
        if (!validate) {
            alarmList.add(String.format(messageFormat, args));
        }
    }

    public void notNullError(Object validate, String messageFormat, Object... args) {
        if (null == validate) {
            errorList.add(String.format(messageFormat, args));
        }
    }

    public void notNullAlarm(Object validate, String messageFormat, Object... args) {
        if (null == validate) {
            alarmList.add(String.format(messageFormat, args));
        }
    }

    public boolean addError(String messageFormat, Object... args) {
        return getErrorList().add(String.format(messageFormat, args));
    }

    public boolean addAlarm(String messageFormat, Object... args) {
        return getAlarmList().add(String.format(messageFormat, args));
    }

    /**
     * 定位问题的自定义标识
     */
    private String uniqueValue;


    private String strategyKey;

    @Override
    public String toString() {
        StringBuilder stringBuilder = new StringBuilder();
        if (!errorList.isEmpty()) {
            stringBuilder.append("参数校验错误结果:");
            stringBuilder.append(errorList.toString());
        }
        if (!alarmList.isEmpty()) {
            stringBuilder.append("参数校验告警结果:");
            stringBuilder.append(alarmList.toString());
        }
        return stringBuilder.append("校验标识:").append(getUniqueValue()).toString();
    }
}
