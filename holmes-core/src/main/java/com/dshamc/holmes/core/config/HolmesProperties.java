package com.dshamc.holmes.core.config;

import com.alibaba.fastjson.JSON;
import com.ctrip.framework.apollo.Config;
import com.ctrip.framework.apollo.enums.PropertyChangeType;
import com.ctrip.framework.apollo.model.ConfigChange;
import com.ctrip.framework.apollo.model.ConfigChangeEvent;
import com.ctrip.framework.apollo.spring.annotation.ApolloConfig;
import com.ctrip.framework.apollo.spring.annotation.ApolloConfigChangeListener;
import com.dshamc.holmes.core.pojo.StrategyNode;
import com.google.common.collect.Maps;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.Map;
import java.util.Set;

/**
 * 配置
 *
 * @author lynn
 * @date 2019/11/11 16:18
 * @since v1.0.0
 */
@Component
@Slf4j
@Data
public class HolmesProperties {

    private Map<String, StrategyNode> strategyNodeTable = Maps.newConcurrentMap();

    @PostConstruct
    public void init() {
        for (String propertyName : holmesConfig.getPropertyNames()) {
            strategyNodeTable.put(propertyName, JSON.parseObject(holmesConfig.getProperty(propertyName, "{}"), StrategyNode.class));
        }
        log.info("HolmesProperties初始化规则完成！！！");
    }

    @ApolloConfig(value = "holmes")
    private Config holmesConfig;

    @ApolloConfigChangeListener(value = {"holmes"})
    public void onChange(ConfigChangeEvent changeEvent) {
        Set<String> changedKeyList = changeEvent.changedKeys();

        for (String changedKey : changedKeyList) {

            if (!changeEvent.isChanged(changedKey)) {
                continue;
            }
            ConfigChange configChange = changeEvent.getChange(changedKey);
            PropertyChangeType changeType = configChange.getChangeType();
            log.info("{}值发生变化，类型是{}", changedKey, changeType);
            if (PropertyChangeType.DELETED.equals(changeType)) {
                strategyNodeTable.remove(changedKey);
            } else {
                strategyNodeTable.put(changedKey, JSON.parseObject(configChange.getNewValue(), StrategyNode.class));
            }
            log.info("{}值发生变化，变更完成", changedKey);
        }
    }
}
