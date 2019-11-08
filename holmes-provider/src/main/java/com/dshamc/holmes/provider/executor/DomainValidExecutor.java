package com.dshamc.holmes.provider.executor;

import com.dshamc.holmes.provider.pojo.Strategy;
import com.dshamc.holmes.provider.pojo.StrategyNode;
import com.dshamc.holmes.ValidateResult;
import com.dshamc.holmes.provider.pojo.ValueType;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.lang.reflect.AccessibleObject;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.List;
import java.util.Map;

@Component
public class DomainValidExecutor extends AbstractValidExecutor {


    @Autowired
    private ValidHandler validHandler;


    @Override
    public void valid(Object param, StrategyNode strategyNode, ValidateResult validateResult) throws Exception {

        if (super.preValid(param, strategyNode, validateResult)) {
            return;
        }

        super.spElExpressionValid(param, strategyNode, validateResult);

        List<StrategyNode> strategyNodeList = strategyNode.getStrategyNodeList();
        Map<String, StrategyNode> stringStrategyNodeMap = Maps.uniqueIndex(strategyNodeList, StrategyNode::getNodeKey);


        Field[] declaredFields = param.getClass().getDeclaredFields();

        for (Field declaredField : declaredFields) {

            //静态成员变量 可能存在Slf4j的logger 静态成员变量
            boolean isStatic = Modifier.isStatic(declaredField.getModifiers());
            if (isStatic) {
                continue;
            }

            // 属性值
            boolean accessible = declaredField.isAccessible();
            declaredField.setAccessible(Boolean.TRUE);
            Object subParam = declaredField.get(param);
            declaredField.setAccessible(accessible);

            // 子属性规则
            StrategyNode subStrategyNode = stringStrategyNodeMap.get(declaredField.getName());

            // 校验
            validHandler.valid(subParam, subStrategyNode, validateResult);
        }


    }



    @Override
    ValueType getValueType() {
        return ValueType.DOMAIN;
    }

    @Override
    public StrategyNode initStrategyNode(String strategyKey, Class<?> type, AccessibleObject accessibleObject) throws Exception {

        // 当前节点的校验规则
        Strategy strategy = new Strategy();
        strategy.setOpen(Boolean.TRUE);
        strategy.setValueType(getValueType());
        strategy.setDescription(StringUtils.EMPTY);
        strategy.setAllowNull(Boolean.FALSE);


        // 当前节点
        StrategyNode strategyNode = new StrategyNode();
        strategyNode.setNodeKey(strategyKey);
        strategyNode.setStrategy(strategy);


        // 检验构建子节点
        Class<?> clazz = this.getClass().getClassLoader().loadClass(type.getTypeName());

        Field[] declaredFields = clazz.getDeclaredFields();

        for (Field declaredField : declaredFields) {
            boolean isStatic = Modifier.isStatic(declaredField.getModifiers());
            if (isStatic) {
                continue;
            }
            StrategyNode fieldStrategyNode = validHandler.initStrategyNode(declaredField.getName(), declaredField.getType(), declaredField);
            strategyNode.getStrategyNodeList().add(fieldStrategyNode);
        }

        return strategyNode;
    }
}
