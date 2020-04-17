package cn.promptness.holmes.core.pojo;

import cn.promptness.holmes.core.exception.HolmesException;
import lombok.Getter;

/**
 * @author lynn
 * @date 2020/3/31 10:22
 * @since v1.0.0
 */
@Getter
public enum ValidateType {

    /**
     *
     */
    IN_VALIDATE(1, "入参校验"),
    OUT_VALIDATE(2, "出参校验");


    private final Integer code;

    private final String desc;


    ValidateType(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static ValidateType getInstance(Integer code) {
        for (ValidateType value : ValidateType.values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        throw new HolmesException();
    }
}
