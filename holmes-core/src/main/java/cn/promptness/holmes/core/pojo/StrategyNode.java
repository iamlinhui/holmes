package cn.promptness.holmes.core.pojo;

import com.alibaba.fastjson.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.google.common.collect.Lists;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

    /**
     * 子节点索引缓存：规则树发布后不再变更，校验期免去每次重建Map
     */
    @JSONField(serialize = false, deserialize = false)
    @JsonIgnore
    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    private transient volatile Map<String, StrategyNode> childMapCache;

    public Map<String, StrategyNode> childMap() {
        Map<String, StrategyNode> map = childMapCache;
        if (map == null) {
            map = new HashMap<>();
            if (strategyNodeList != null) {
                for (StrategyNode child : strategyNodeList) {
                    map.put(child.getNodeKey(), child);
                }
            }
            childMapCache = map;
        }
        return map;
    }

    public void setStrategyNodeList(List<StrategyNode> strategyNodeList) {
        this.strategyNodeList = strategyNodeList;
        this.childMapCache = null;
    }

}
