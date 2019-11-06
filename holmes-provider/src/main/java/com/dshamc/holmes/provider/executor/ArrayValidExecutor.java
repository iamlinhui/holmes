package com.dshamc.holmes.provider.executor;

import com.dshamc.holmes.SpElUtil;
import com.dshamc.holmes.Strategy;
import com.dshamc.holmes.StrategyNode;
import com.dshamc.holmes.ValueType;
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
import java.util.Objects;

@Component
public class ArrayValidExecutor extends AbstractValidExecutor {


    @Resource
    private ValidHandler validHandler;

    @Override
    public void validHandle(Object param, StrategyNode strategyNode) throws Exception {

        // 当前节点的校验规则
        Strategy strategy = strategyNode.getStrategy();

        // 开关是否打开
        if (!Objects.equals(Boolean.TRUE, strategy.getOpen())) {
            return;
        }
        // 规则允许为空 && 参数值也是空
        if (Objects.equals(Boolean.TRUE, strategy.getAllowNull()) && Objects.isNull(param)) {
            return;
        }

        Assert.notNull(param, String.format("%s参数值为空！", strategyNode.getNodeKey()));


        Boolean result = SpElUtil.parse("#cusExpectRepays?.size() eq #cusExpectRepays.?[loanTerm eq #cusExpectRepays?.size()].size()", ImmutableMap.of(strategyNode.getNodeKey(), param), Boolean.class);
        Assert.isTrue(result, String.format("[%s]SpEl校验不通过!!!", strategyNode.getNodeKey()));

        List<StrategyNode> strategyNodeList = strategyNode.getStrategyNodeList();

        Map<String, StrategyNode> stringStrategyNodeMap = Maps.uniqueIndex(strategyNodeList, StrategyNode::getNodeKey);
        Collection list = (Collection) param;
        for (Object object : list) {
            ValueType valueType = ValueType.getInstance(object.getClass());
            validHandler.valid(valueType, object, stringStrategyNodeMap.get(strategyNode.getNodeKey()));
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
