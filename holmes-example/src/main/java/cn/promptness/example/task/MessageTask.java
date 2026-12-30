package cn.promptness.example.task;

import cn.promptness.holmes.core.pojo.MessageCarrier;
import cn.promptness.holmes.core.pojo.ValidateType;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.lang.reflect.Type;
import java.util.Collections;
import java.util.Map;
import java.util.Set;

/**
 * 发送企业微信
 *
 * @author lynn
 * @date 2019/12/13 18:55
 * @since v1.0.0
 */
@Component
@Slf4j
public class MessageTask {

    private static final Type IGNORE_MAP_TYPE = new TypeReference<Map<String, Set<String>>>() {}.getType();

    @Value("${ignore.message:{}}")
    private String ignoreMessageMapStr;

    @Value("${ignore.global.message:}")
    private Set<String> ignoreGlobalMessageMap;

    /**
     * 忽略规则解析缓存：配置串不变时复用解析结果，避免每条消息都反序列化
     */
    private volatile IgnoreRule ignoreRule;

    private static final class IgnoreRule {
        private final String source;
        private final Map<String, Set<String>> map;

        private IgnoreRule(String source, Map<String, Set<String>> map) {
            this.source = source;
            this.map = map;
        }
    }

    private Map<String, Set<String>> ignoreMessageMap() {
        String source = ignoreMessageMapStr;
        if (source == null || source.isEmpty()) {
            return Collections.emptyMap();
        }
        IgnoreRule rule = ignoreRule;
        if (rule == null || !source.equals(rule.source)) {
            Map<String, Set<String>> parsed = JSON.parseObject(source, IGNORE_MAP_TYPE);
            rule = new IgnoreRule(source, parsed != null ? parsed : Collections.emptyMap());
            ignoreRule = rule;
        }
        return rule.map;
    }


    @Async
    @EventListener
    public void sendMessage(MessageCarrier messageCarrier) {


        if (isIgnore(messageCarrier)) {
            return;
        }

        ValidateType validateType = ValidateType.getInstance(messageCarrier.getType());

        // 校验类型 1:入参 2:出参
        String title = String.format("%s%s", messageCarrier.getService(), validateType.getDesc());
        String content = String.format("param:%s,response:%s,report:%s", messageCarrier.getRequest(), messageCarrier.getResponse(), messageCarrier.toString());
        log.warn("{}{}", title, content);


    }


    private boolean isIgnore(MessageCarrier messageCarrier) {

        if (CollectionUtils.isEmpty(messageCarrier.getAlarmList()) && CollectionUtils.isEmpty(messageCarrier.getExceptionList())) {
            return true;
        }

        // 全局的忽略消息  eg:重放的标识的可能会走到预发布,这时候需要区分这批数据做过滤  包含即过滤
        for (String ignoreGlobalMessage : ignoreGlobalMessageMap) {
            if (messageCarrier.getAlarmList().contains(ignoreGlobalMessage) || messageCarrier.getExceptionList().contains(ignoreGlobalMessage)) {
                return true;
            }
        }

        // {"1090":["repayFee参数值[-100]最小值范围告警！","repayFee参数值[-200]最小值范围告警！"]}  仅存在就过滤
        Map<String, Set<String>> ignoreMessageMap = ignoreMessageMap();

        // 过滤需要发送告警的消息
        String strategyKey = messageCarrier.getStrategyKey();

        if (!ignoreMessageMap.containsKey(strategyKey)) {
            return false;
        }
        Set<String> differenceAlarm = Sets.difference(messageCarrier.getAlarmList(), ignoreMessageMap.get(strategyKey));
        Set<String> differenceException = Sets.difference(messageCarrier.getExceptionList(), ignoreMessageMap.get(strategyKey));
        return differenceAlarm.isEmpty() && differenceException.isEmpty();
    }

}
