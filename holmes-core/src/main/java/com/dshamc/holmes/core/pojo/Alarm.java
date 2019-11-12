package com.dshamc.holmes.core.pojo;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.google.common.collect.Lists;
import lombok.Data;

import java.util.List;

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
     * SpEl表达式
     */
    private List<String> spElExpressionList = Lists.newArrayList();
}
