package cn.promptness.holmes.core.config;

import cn.promptness.holmes.core.pojo.StrategyNode;
import com.alibaba.fastjson.JSON;
import com.ctrip.framework.apollo.Config;
import com.ctrip.framework.apollo.ConfigService;
import com.ctrip.framework.apollo.enums.PropertyChangeType;
import com.ctrip.framework.apollo.model.ConfigChange;
import com.ctrip.framework.apollo.model.ConfigChangeEvent;
import com.ctrip.framework.apollo.spring.annotation.ApolloConfig;
import com.ctrip.framework.apollo.spring.annotation.ApolloConfigChangeListener;
import com.ctrip.framework.apollo.spring.config.PropertySourcesProcessor;
import com.google.common.collect.Maps;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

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

    private Boolean isConfigApollo = Boolean.FALSE;

    @ConditionalOnBean(PropertySourcesProcessor.class)
    @Configuration
    @Data
    class ApolloHolmesLoad {

        @PostConstruct
        public void init() {
            isConfigApollo = Boolean.TRUE;
            if (holmesConfig == null) {
                return;
            }
            for (String propertyName : holmesConfig.getPropertyNames()) {
                strategyNodeTable.put(propertyName, JSON.parseObject(holmesConfig.getProperty(propertyName, "{}"), StrategyNode.class));
            }
            log.info("HolmesProperties从配置中心加载配置，初始化规则完成！！！");
        }

        /**
         * 校验策略配置
         */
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

    /**
     * holmes参数校验是告警打日志还是抛异常 [true是打告警日志,false是抛异常 默认false]
     *
     * @author lynn
     * @date 2019/12/13 17:20
     * @since v1.0.0
     */
    @Value("${holmes.alarm.switch:true}")
    private boolean alarmSwitch;
    public boolean isHolmesAlarm() {
        if (getIsConfigApollo()) {
            return ConfigService.getAppConfig().getBooleanProperty("holmes.alarm.switch", true);
        } else {
            return alarmSwitch;
        }
    }

    @Value("${holmes.print.switch:false}")
    private boolean printSwitch;
    public boolean printLog() {
        if (getIsConfigApollo()) {
            return ConfigService.getAppConfig().getBooleanProperty("holmes.print.switch", false);
        } else {
            return printSwitch;
        }
    }

    /**
     * 接收微信告警的人员名单
     *
     * @author lynn
     * @date 2019/12/13 18:34
     * @since v1.0.0
     */
    @Value("${holmes.user.list:}")
    private String[] userArray;
    public String[] getUserArray() {
        if (getIsConfigApollo()) {
            return ConfigService.getAppConfig().getArrayProperty("holmes.user.list", ",", new String[]{});
        } else {
            return userArray;
        }
    }

    @Value("${holmes.message.topic:}")
    private String messageTopic;
    public String getMqTopic() {
        if (getIsConfigApollo()) {
            return ConfigService.getAppConfig().getProperty("holmes.message.topic", StringUtils.EMPTY);
        } else {
            return messageTopic;
        }
    }
}
