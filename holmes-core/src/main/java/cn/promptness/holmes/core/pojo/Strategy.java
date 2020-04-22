package cn.promptness.holmes.core.pojo;


import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author lynn
 * @date 2019/11/5 14:57
 * @since v1.0.0
 */
@EqualsAndHashCode(callSuper = true)
@Data
@JsonInclude(value = JsonInclude.Include.NON_NULL)
public class Strategy extends Alarm {

    /**
     * 值类型
     */
    private ValueType valueType;

    /**
     * 描述
     */
    private String description;

    /**
     * 默认值
     */
    private Object defaultValue;


    /**
     * 告警条件 告警分类 针对这些条件做告警处理
     */
    private Alarm alarm;

}



