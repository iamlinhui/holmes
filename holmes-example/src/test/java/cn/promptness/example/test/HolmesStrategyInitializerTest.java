package cn.promptness.example.test;

import cn.promptness.example.BookApplication;
import cn.promptness.holmes.core.config.HolmesProperties;
import cn.promptness.holmes.core.pojo.Holmes;
import cn.promptness.holmes.core.pojo.StrategyNode;
import cn.promptness.holmes.core.pojo.ValueType;
import com.alibaba.fastjson.JSON;
import lombok.Data;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 启动自动补全规则骨架：只补缺失key、不覆盖已有配置、可导出properties
 */
@SpringBootTest(classes = {BookApplication.class, HolmesStrategyInitializerTest.ExtraService.class},
        properties = "holmes.init.export=target/holmes-generated-test.properties")
public class HolmesStrategyInitializerTest {

    @Resource
    private HolmesProperties holmesProperties;

    public static class ExtraService {
        @Holmes(inStrategyKey = "'inExtraDemo'", outStrategyKey = "'outExtraDemo'", describe = "初始化器演示")
        public ExtraOrder create(ExtraOrder order) {
            return order;
        }
    }

    @Data
    public static class ExtraOrder {
        private String no;
        private ExtraAddress address;
        private List<String> tags;
    }

    @Data
    public static class ExtraAddress {
        private String city;
    }

    private static StrategyNode child(StrategyNode parent, String key) {
        return parent.getStrategyNodeList().stream().filter(n -> n.getNodeKey().equals(key)).findFirst().orElse(null);
    }

    @Test
    public void fillsMissingKeysWithoutOverwriting() {
        Map<String, StrategyNode> table = holmesProperties.getStrategyNodeTable();

        // 缺失的key被自动补全，嵌套对象递归展开
        StrategyNode in = table.get("inExtraDemo");
        assertNotNull(in);
        assertEquals(ValueType.ROOT, in.getStrategy().getValueType());
        StrategyNode order = child(in, "order");
        assertEquals(ValueType.DOMAIN, order.getStrategy().getValueType());
        assertEquals(ValueType.DOMAIN, child(order, "address").getStrategy().getValueType());
        assertNotNull(child(child(order, "address"), "city"));
        assertEquals(ValueType.ARRAY, child(order, "tags").getStrategy().getValueType());
        assertEquals(ValueType.STRING, child(child(order, "tags"), "tags").getStrategy().getValueType());
        assertNotNull(table.get("outExtraDemo"));

        // 骨架不带0阈值陷阱
        assertNull(child(order, "no").getStrategy().getMaxLength());

        // 已有配置不被覆盖：本地文件里outGetBook的name节点maxLength=0原样保留
        StrategyNode outBook = table.get("outGetBook");
        StrategyNode name = child(child(outBook, "outGetBook"), "name");
        assertEquals(Long.valueOf(0L), name.getStrategy().getMaxLength());
    }

    @Test
    public void exportsImportableProperties() throws Exception {
        Path path = Paths.get("target/holmes-generated-test.properties");
        assertTrue(Files.exists(path));
        Properties properties = new Properties();
        try (InputStream inputStream = Files.newInputStream(path)) {
            properties.load(inputStream);
        }
        assertTrue(properties.containsKey("inExtraDemo"));
        assertTrue(properties.containsKey("outExtraDemo"));
        StrategyNode parsed = JSON.parseObject(properties.getProperty("inExtraDemo"), StrategyNode.class);
        assertEquals("inExtraDemo", parsed.getNodeKey());
        assertEquals(ValueType.ROOT, parsed.getStrategy().getValueType());
    }
}