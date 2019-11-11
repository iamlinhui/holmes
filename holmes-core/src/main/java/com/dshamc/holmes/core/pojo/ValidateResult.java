package com.dshamc.holmes.core.pojo;

import com.google.common.collect.Lists;
import lombok.Data;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Objects;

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
    private List<String> errorList = Lists.newArrayList();


    /**
     * 校验告警信息
     */
    private List<String> alarmList = Lists.newArrayList();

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
        if (Objects.isNull(validate)) {
            errorList.add(message);
        }
    }

    public void notNullAlarm(Object validate, String message) {
        if (Objects.isNull(validate)) {
            alarmList.add(message);
        }
    }
}
