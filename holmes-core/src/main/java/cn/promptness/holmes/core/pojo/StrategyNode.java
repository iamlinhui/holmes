package cn.promptness.holmes.core.pojo;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.google.common.collect.Lists;
import lombok.Data;

import java.util.List;

/**
 * 规则树节点
 *
 * @author lynn
 * @date 2019/11/5 17:48
 * @since v1.0.0
 */
@Data
@JsonInclude(value = JsonInclude.Include.NON_NULL)
public class StrategyNode {

    private String nodeKey;

    private Strategy strategy;

    private List<StrategyNode> strategyNodeList = Lists.newArrayList();

}
