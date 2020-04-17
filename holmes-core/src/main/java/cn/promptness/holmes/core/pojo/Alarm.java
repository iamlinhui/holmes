package cn.promptness.holmes.core.pojo;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.google.common.collect.Sets;
import lombok.Data;

import java.util.Set;

/**
 * 告警
 *
 * @author lynn
 * @date 2019/11/8 15:19
 * @since v1.0.0
 */
@Data
@JsonInclude(value = JsonInclude.Include.NON_NULL)
public class Alarm {

    /**
     * 当前告警是否开启
     */
    private Boolean open;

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
     * 枚举列表
     */
    private Set<String> enumStrategyList = Sets.newHashSet();
}
