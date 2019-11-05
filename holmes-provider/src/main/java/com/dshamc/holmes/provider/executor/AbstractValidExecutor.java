package com.dshamc.holmes.provider.executor;

import com.dshamc.holmes.Strategy;
import com.dshamc.holmes.StrategyNode;
import com.dshamc.holmes.ValueType;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;

public abstract class AbstractValidExecutor {


    @Resource
    private ValidHandler validHandler;

    public abstract Object validHandle(Object o, Strategy strategy);


    abstract ValueType getValueType();

    @PostConstruct
    public void register() {
        validHandler.register(getValueType(), this);
    }

    public abstract StrategyNode initStrategyNode(Class<?> type) throws Exception;
}
