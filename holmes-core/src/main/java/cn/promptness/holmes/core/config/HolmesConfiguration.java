package cn.promptness.holmes.core.config;

import cn.promptness.holmes.core.pojo.StrategyNode;
import com.alibaba.fastjson.JSON;
import lombok.Getter;
import lombok.Setter;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.ResourceLoaderAware;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.core.Ordered;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;

import java.io.InputStream;
import java.util.Map;
import java.util.Properties;

/**
 * HolmesConfiguration
 *
 * @author lynn
 * @date 2020/4/17 20:04
 * @since v1.0.0
 */
@EnableAspectJAutoProxy(proxyTargetClass = true)
@ComponentScan(basePackages = "cn.promptness.holmes.core")
@Configuration
@Slf4j
public class HolmesConfiguration implements ApplicationListener<ApplicationReadyEvent>, ResourceLoaderAware, Ordered {

    private ResourceLoader resourceLoader;

    private final HolmesProperties holmesProperties;

    /**
     * eg:classpath:/holmes.properties
     */
    @Getter @Setter
    private String[] resources;

    public HolmesConfiguration(HolmesProperties holmesProperties) {
        this.holmesProperties = holmesProperties;
    }

    @SneakyThrows
    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {

        boolean empty = holmesProperties.getStrategyNodeTable().isEmpty();

        if (resources == null || resources.length == 0 || !empty) {
            return;
        }

        for (String resource : resources) {
            Resource resourceIs = resourceLoader.getResource(resource);
            boolean exists = resourceIs.exists();
            if (exists) {
                Properties properties = new Properties();
                try (InputStream inputStream = resourceIs.getInputStream()) {
                    properties.load(inputStream);
                }

                Map<String, StrategyNode> strategyNodeTable = holmesProperties.getStrategyNodeTable();
                for (Map.Entry<Object, Object> entry : properties.entrySet()) {
                    strategyNodeTable.put(entry.getKey().toString(), JSON.parseObject(entry.getValue().toString(), StrategyNode.class));
                }
            }
        }
        log.info("HolmesProperties从本地文件加载配置，初始化规则完成！！！");
    }

    @Override
    public void setResourceLoader(ResourceLoader resourceLoader) {
        this.resourceLoader = resourceLoader;
    }

    /**
     * 本地文件加载必须先于 HolmesStrategyInitializer 的自动补全
     */
    @Override
    public int getOrder() {
        return 0;
    }
}
