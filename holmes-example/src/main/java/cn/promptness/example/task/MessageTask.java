package cn.promptness.example.task;

import cn.promptness.holmes.core.pojo.MessageCarrier;
import cn.promptness.holmes.core.pojo.ValidateType;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.ctrip.framework.apollo.Config;
import com.ctrip.framework.apollo.ConfigService;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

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


    @Async
    @EventListener
    public void sendMessage(MessageCarrier messageCarrier) {


        Config appConfig = ConfigService.getAppConfig();
        if (isIgnore(messageCarrier, appConfig)) {
            return;
        }

        ValidateType validateType = ValidateType.getInstance(messageCarrier.getType());

        // 校验类型 1:入参 2:出参
        String title = String.format("%s%s", messageCarrier.getService(), validateType.getDesc());
        String content = String.format("param:%s,response:%s,report:%s", JSON.toJSONString(messageCarrier.getRequest()), JSON.toJSONString(messageCarrier.getResponse()), messageCarrier.toString());
        log.warn("{}{}", title, content);


    }


    private boolean isIgnore(MessageCarrier messageCarrier, Config appConfig) {

        if (CollectionUtils.isEmpty(messageCarrier.getAlarmList()) && CollectionUtils.isEmpty(messageCarrier.getExceptionList())) {
            return true;
        }

        // 全局的忽略消息  eg:重放的标识的可能会走到预发布,这时候需要区分这批数据做过滤  包含即过滤
        Set<String> ignoreGlobalMessageMap = JSON.parseObject(appConfig.getProperty("ignore.global.message", "[]"), new TypeReference<Set<String>>() {
        }.getType());
        for (String ignoreGlobalMessage : ignoreGlobalMessageMap) {
            if (messageCarrier.getAlarmList().contains(ignoreGlobalMessage) || messageCarrier.getExceptionList().contains(ignoreGlobalMessage)) {
                return true;
            }
        }

        // {"1090":["repayFee参数值[-100]最小值范围告警！","repayFee参数值[-200]最小值范围告警！"]}  仅存在就过滤
        Map<Integer, Set<String>> ignoreMessageMap = JSON.parseObject(appConfig.getProperty("ignore.message", "{}"), new TypeReference<Map<Integer, Set<String>>>() {
        }.getType());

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
