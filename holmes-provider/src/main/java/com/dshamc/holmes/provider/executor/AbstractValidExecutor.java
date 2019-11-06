package com.dshamc.holmes.provider.executor;

import com.dshamc.holmes.Strategy;
import com.dshamc.holmes.StrategyNode;
import com.dshamc.holmes.ValueType;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.lang.reflect.AccessibleObject;

public abstract class AbstractValidExecutor {

    @Resource
    private ValidHandler validHandler;

    @PostConstruct
    public void register() {
        validHandler.register(getValueType(), this);
    }

    abstract ValueType getValueType();

    public abstract void validHandle(Object param, StrategyNode strategyNode) throws IllegalAccessException;

    public abstract StrategyNode initStrategyNode(String strategyKey, Class<?> type, AccessibleObject accessibleObject) throws Exception;
}
