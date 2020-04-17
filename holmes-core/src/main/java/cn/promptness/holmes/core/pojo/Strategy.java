package cn.promptness.holmes.core.pojo;


import com.fasterxml.jackson.annotation.JsonInclude;
import com.google.common.collect.Sets;
import lombok.Data;

import java.util.Set;

/**
 * @author lynn
 * @date 2019/11/5 14:57
 * @since v1.0.0
 */
@Data
@JsonInclude(value = JsonInclude.Include.NON_NULL)
public class Strategy {


    /**
     * 当前策略是否开启
     */
    private Boolean open;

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
     * 枚举列表
     */
    private Set<String> enumStrategyList = Sets.newHashSet();

    /**
     * 最小长度/最小值
     */
    private Long minLength;

    /**
     * 最大长度/最大值
     */
    private Long maxLength;

    /**
     * 正则表达式
     */
    private String pattern;


    /**
     * 是否允许为空
     */
    private Boolean allowNull;


    /**
     * SpEl表达式
     */
    private Set<String> spElExpressionList = Sets.newHashSet();


    /**
     * 告警条件 告警分类 针对这些条件做告警处理
     */
    private Alarm alarm;

}



