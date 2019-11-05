package com.dshamc.holmes.provider.executor;

import com.dshamc.holmes.Strategy;
import com.dshamc.holmes.StrategyNode;
import com.dshamc.holmes.ValueType;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.lang.reflect.AccessibleObject;
import java.lang.reflect.Field;

@Component
public class DomainValidExecutor extends AbstractValidExecutor {


    @Autowired
    private ValidHandler validHandler;


    @Override
    public Object validHandle(Object param, Strategy strategy) {


        return null;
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
            StrategyNode fieldStrategyNode = validHandler.initStrategyNode(declaredField.getName(), declaredField.getType(), declaredField);
            strategyNode.getStrategyNodeList().add(fieldStrategyNode);
        }

        return strategyNode;
    }
}
