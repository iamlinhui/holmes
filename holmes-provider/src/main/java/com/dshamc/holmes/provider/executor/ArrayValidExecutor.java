package com.dshamc.holmes.provider.executor;

import com.dshamc.holmes.provider.pojo.Strategy;
import com.dshamc.holmes.provider.pojo.StrategyNode;
import com.dshamc.holmes.provider.pojo.ValueType;
import com.dshamc.holmes.provider.utils.AssertUtil;
import com.dshamc.holmes.provider.utils.SpElUtil;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

import javax.annotation.Resource;
import java.lang.reflect.*;
import java.util.Collection;
import java.util.List;
import java.util.Map;

@Component
public class ArrayValidExecutor extends AbstractValidExecutor {


    @Resource
    private ValidHandler validHandler;

    @Override
    public void validHandle(Object param, StrategyNode strategyNode) throws Exception {

        // 前置校验
        if (super.preValid(param, strategyNode)) {
            return;
        }

        Collection listParam = (Collection) param;

        // 当前节点规则
        Strategy strategy = strategyNode.getStrategy();

        // 校验集合大小
        AssertUtil.isTrue(listParam.size() <= strategy.getMaxLength() && listParam.size() >= strategy.getMinLength(), String.format("%s集合大小不合法", strategyNode.getNodeKey()));

        // 校验SpEl 表达式
        super.spElExpressionValid(param, strategyNode);

        // 内部范型对象的规则
        List<StrategyNode> strategyNodeList = strategyNode.getStrategyNodeList();

        Map<String, StrategyNode> stringStrategyNodeMap = Maps.uniqueIndex(strategyNodeList, StrategyNode::getNodeKey);
        for (Object object : listParam) {
            StrategyNode childrenStrategyNode = stringStrategyNodeMap.get(strategyNode.getNodeKey());
            validHandler.valid(object, childrenStrategyNode);
        }

    }


    @Override
    ValueType getValueType() {
        return ValueType.ARRAY;
    }

    @Override
    public StrategyNode initStrategyNode(String strategyKey, Class<?> type, AccessibleObject accessibleObject) throws Exception {

        // 获取list中的泛型类型 FIXME: 2019/11/5 多个泛型待优化
        Class<?> clazz;
        if (accessibleObject instanceof Field) {
            Type genericType = ((Field) accessibleObject).getGenericType();
            ParameterizedType pt = (ParameterizedType) genericType;
            clazz = (Class<?>) pt.getActualTypeArguments()[0];
        } else {
            Type genericParameterType = ((Method) accessibleObject).getGenericParameterTypes()[0];
            Type actualTypeArgument = ((ParameterizedType) genericParameterType).getActualTypeArguments()[0];
            clazz = (Class<?>) actualTypeArgument;
        }


        Strategy strategy = new Strategy();
        strategy.setOpen(Boolean.TRUE);
        strategy.setValueType(getValueType());
        strategy.setDescription(StringUtils.EMPTY);
        strategy.setDefaultValue(Lists.newArrayList());
        strategy.setMinLength(0L);
        strategy.setMaxLength(0L);
        strategy.setAllowNull(Boolean.FALSE);


        StrategyNode strategyNode = new StrategyNode();
        strategyNode.setNodeKey(strategyKey);
        strategyNode.setStrategy(strategy);


        // 初始化集合中 值的校验规则
        StrategyNode innerStrategyNode = validHandler.initStrategyNode(strategyKey, clazz, accessibleObject);
        strategyNode.getStrategyNodeList().add(innerStrategyNode);


        return strategyNode;
    }
}
