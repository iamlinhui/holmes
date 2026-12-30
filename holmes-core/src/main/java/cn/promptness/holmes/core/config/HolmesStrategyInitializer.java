package cn.promptness.holmes.core.config;

import cn.promptness.holmes.core.pojo.Holmes;
import cn.promptness.holmes.core.pojo.StrategyNode;
import cn.promptness.holmes.core.utils.StrategyNodeUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.ClassUtils;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 启动时扫描容器内所有 @Holmes 方法，按方法签名自动生成规则骨架，补齐配置中心 / 本地文件里缺失的策略。
 * <p>
 * 已有配置永远优先（putIfAbsent），不会覆盖；生成的骨架只做必填校验，阈值 / 正则 / 枚举告警留空待配置。
 * 配置 holmes.init.export 可把生成的骨架导出为 properties 文件，直接粘贴到 Apollo 或导入 Holmes Studio 继续编辑。
 *
 * @author lynn
 * @since v1.0.0
 */
@Component
@Slf4j
public class HolmesStrategyInitializer implements ApplicationListener<ApplicationReadyEvent>, Ordered {

    @Resource
    private HolmesProperties holmesProperties;
    @Resource
    private StrategyNodeUtil strategyNodeUtil;

    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {

        if (!holmesProperties.isInitSwitch()) {
            return;
        }

        ConfigurableApplicationContext context = event.getApplicationContext();
        Map<String, StrategyNode> strategyNodeTable = holmesProperties.getStrategyNodeTable();
        Set<Class<?>> scannedClasses = new HashSet<>();
        List<StrategyNode> generated = new ArrayList<>();

        for (String beanName : context.getBeanDefinitionNames()) {
            Class<?> beanType;
            try {
                beanType = context.getType(beanName);
            } catch (Exception e) {
                continue;
            }
            if (beanType == null) {
                continue;
            }
            beanType = ClassUtils.getUserClass(beanType);
            if (!scannedClasses.add(beanType) || !hasHolmesMethod(beanType)) {
                continue;
            }
            try {
                for (StrategyNode root : strategyNodeUtil.initStrategy(beanType)) {
                    if (strategyNodeTable.putIfAbsent(root.getNodeKey(), root) == null) {
                        generated.add(root);
                    }
                }
            } catch (Exception e) {
                log.warn("Holmes为[{}]自动生成规则骨架失败: {}", beanType.getName(), e.getMessage());
            }
        }

        if (generated.isEmpty()) {
            return;
        }

        String keys = generated.stream().map(StrategyNode::getNodeKey).collect(Collectors.joining(", "));
        log.info("Holmes自动生成{}条规则骨架（已有配置优先）: {}", generated.size(), keys);

        String exportPath = holmesProperties.getInitExportPath();
        if (StringUtils.hasText(exportPath)) {
            export(generated, exportPath);
        }
    }

    private static boolean hasHolmesMethod(Class<?> beanType) {
        for (Method method : beanType.getMethods()) {
            if (AnnotationUtils.findAnnotation(method, Holmes.class) != null) {
                return true;
            }
        }
        return false;
    }

    private void export(List<StrategyNode> generated, String exportPath) {
        StringBuilder content = new StringBuilder();
        for (StrategyNode root : generated) {
            content.append(root.getNodeKey()).append('=').append(JSON.toJSONString(root)).append('\n');
        }
        try {
            Path path = Paths.get(exportPath);
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }
            Files.write(path, content.toString().getBytes(StandardCharsets.UTF_8));
            log.info("Holmes规则骨架已导出: {}（可粘贴到Apollo或导入Holmes Studio）", path.toAbsolutePath());
        } catch (Exception e) {
            log.warn("Holmes规则骨架导出失败[{}]: {}", exportPath, e.getMessage());
        }
    }

    /**
     * 排在 HolmesConfiguration（本地文件加载）与 Apollo 加载之后，只补缺失的 key
     */
    @Override
    public int getOrder() {
        return LOWEST_PRECEDENCE;
    }
}