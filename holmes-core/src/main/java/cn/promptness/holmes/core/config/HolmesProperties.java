package cn.promptness.holmes.core.config;

import cn.promptness.holmes.core.pojo.StrategyNode;
import com.google.common.collect.Maps;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Map;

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

    /**
     * holmes参数校验是告警打日志还是抛异常 [true是打告警日志,false是抛异常 默认false]
     *
     * @author lynn
     * @date 2019/12/13 17:20
     * @since v1.0.0
     */
    @Value("${holmes.alarm.switch:true}")
    private boolean alarmSwitch;

    @Value("${holmes.print.switch:false}")
    private boolean printSwitch;

    /**
     * 启动时扫描 @Holmes 方法，按方法签名自动生成缺失的规则骨架 [默认true 已有配置优先，不会覆盖]
     */
    @Value("${holmes.init.switch:true}")
    private boolean initSwitch;

    /**
     * 自动生成的规则骨架导出为 properties 文件的路径 [可选 用于粘贴到 Apollo 或导入 Holmes Studio]
     */
    @Value("${holmes.init.export:}")
    private String initExportPath;


    /**
     * 接收微信告警的人员名单
     *
     * @author lynn
     * @date 2019/12/13 18:34
     * @since v1.0.0
     */
    @Value("${holmes.user.list:}")
    private String[] userArray;

    @Value("${holmes.message.topic:}")
    private String messageTopic;
}
