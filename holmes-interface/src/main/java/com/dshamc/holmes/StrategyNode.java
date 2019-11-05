package com.dshamc.holmes;

import com.google.common.collect.Lists;
import lombok.Data;

import java.util.List;

@Data
public class StrategyNode {

    private String nodeKey;

    private Strategy strategy;

    List<StrategyNode> strategyNodeList = Lists.newArrayList();

}
