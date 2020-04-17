package cn.promptness.holmes.core.utils;

import cn.promptness.holmes.core.pojo.StrategyNode;
import com.google.common.collect.Maps;

import java.util.List;
import java.util.Map;

/**
 * cover jdk1.7
 *
 * @author lynn
 * @date 2019/11/13 10:05
 * @since v1.0.0
 */
public class StrategyNodeUtil {

    public static Map<String, StrategyNode> toMap(List<StrategyNode> strategyNodeList) {


        Map<String, StrategyNode> stringStrategyNodeMap = Maps.newHashMap();

        for (StrategyNode strategyNode : strategyNodeList) {
            stringStrategyNodeMap.put(strategyNode.getNodeKey(), strategyNode);
        }

        return stringStrategyNodeMap;

    }
}
