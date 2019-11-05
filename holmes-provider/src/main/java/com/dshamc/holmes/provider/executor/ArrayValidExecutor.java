package com.dshamc.holmes.provider.executor;

import com.alibaba.fastjson.JSON;
import com.dshamc.holmes.Strategy;
import com.dshamc.holmes.StrategyNode;
import com.dshamc.holmes.ValueType;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.lang.reflect.*;

@Component
public class ArrayValidExecutor extends AbstractValidExecutor {


    @Resource
    private ValidHandler validHandler;

    @Override
    public Object validHandle(Object o, Strategy strategy) {
        return null;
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
