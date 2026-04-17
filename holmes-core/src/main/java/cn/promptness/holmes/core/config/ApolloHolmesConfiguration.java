package cn.promptness.holmes.core.config;

import cn.promptness.holmes.core.pojo.StrategyNode;
import com.alibaba.fastjson.JSON;
import com.ctrip.framework.apollo.Config;
import com.ctrip.framework.apollo.enums.PropertyChangeType;
import com.ctrip.framework.apollo.model.ConfigChange;
import com.ctrip.framework.apollo.model.ConfigChangeEvent;
import com.ctrip.framework.apollo.spring.annotation.ApolloConfig;
import com.ctrip.framework.apollo.spring.annotation.ApolloConfigChangeListener;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Configuration;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.Map;
import java.util.Set;

/**
 * Apollo配置中心加载Holmes校验规则
 *
 * @author lynn
 * @since v1.0.0
 */
@Configuration
@ConditionalOnClass(name = "com.ctrip.framework.apollo.spring.config.PropertySourcesProcessor")
@Slf4j
public class ApolloHolmesConfiguration {

    @Resource
    private HolmesProperties holmesProperties;

    /**
     * 校验策略配置
     */
    @ApolloConfig(value = "holmes")
    private Config holmesConfig;

    @PostConstruct
    public void init() {
        Map<String, StrategyNode> strategyNodeTable = holmesProperties.getStrategyNodeTable();
        if (holmesConfig == null || holmesConfig.getPropertyNames().isEmpty()) {
            return;
        }
        for (String propertyName : holmesConfig.getPropertyNames()) {
            strategyNodeTable.put(propertyName, JSON.parseObject(holmesConfig.getProperty(propertyName, "{}"), StrategyNode.class));
        }
        log.info("HolmesProperties从配置中心加载配置，初始化规则完成！！！");
    }

    @ApolloConfigChangeListener(value = {"holmes"})
    public void onChange(ConfigChangeEvent changeEvent) {
        Map<String, StrategyNode> strategyNodeTable = holmesProperties.getStrategyNodeTable();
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

