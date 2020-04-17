package cn.promptness.holmes.core.pojo;

import com.alibaba.fastjson.JSON;
import com.google.common.collect.Sets;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.ApplicationEvent;

import java.util.Set;

/**
 * 告警消息载体
 *
 * @author lynn
 * @date 2019/12/13 18:11
 * @since v1.0.0
 */
@Getter
@Setter
public class MessageCarrier extends ApplicationEvent {

    /**
     * Create a new ApplicationEvent.
     */
    public MessageCarrier() {
        super(StringUtils.EMPTY);
    }

    /**
     * 渠道号
     */
    private Integer loanChannelId;

    /**
     * 资产号
     */
    private String assetId;

    /**
     * 请求参数
     */
    private String request;

    /**
     * 响应参数
     */
    private String response;

    /**
     * 异常校验信息说明
     */
    private Set<String> exceptionList = Sets.newHashSet();

    /**
     * 告警校验信息说明
     */
    private Set<String> alarmList = Sets.newHashSet();

    /**
     * 当前校验接口标示;
     */
    private String service;

    /**
     * 校验类型 1:入参 2:出参
     */
    private Integer type;

    /**
     * 接受人列表
     */
    private String[] userArray;

    /**
     * mq 消息队列
     */
    private String mqTopic;

    @Override
    public String toString() {
        StringBuilder stringBuilder = new StringBuilder();
        if (!exceptionList.isEmpty()) {
            stringBuilder.append("参数校验错误结果:");
            stringBuilder.append(JSON.toJSONString(exceptionList));
        }
        if (!alarmList.isEmpty()) {
            stringBuilder.append("参数校验告警结果:");
            stringBuilder.append(JSON.toJSONString(alarmList));
        }
        return stringBuilder.append(" LoanChannelId:").append(getLoanChannelId())
                .append(" AssetId:").append(getAssetId()).toString();
    }

}
