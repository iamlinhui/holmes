package cn.promptness.example.test;

import cn.promptness.holmes.core.executor.*;
import cn.promptness.holmes.core.pojo.Holmes;
import cn.promptness.holmes.core.pojo.StrategyNode;
import cn.promptness.holmes.core.pojo.ValidateResult;
import cn.promptness.holmes.core.pojo.ValueType;
import cn.promptness.holmes.core.utils.StrategyNodeUtil;
import com.alibaba.fastjson.JSON;
import lombok.Data;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * initStrategyNode 规则骨架生成链路测试（不启动Spring容器，手工装配执行器）
 */
public class StrategyNodeInitTest {

    private static StrategyNodeUtil strategyNodeUtil;
    private static HolmesHandler handler;

    @BeforeAll
    static void setup() throws Exception {
        handler = new HolmesHandler();
        AbstractValidExecutor[] executors = {
                new StringValidExecutor(), new IntegerValidExecutor(), new LongValidExecutor(),
                new DoubleValidExecutor(), new BigDecimalValidExecutor(), new DateValidExecutor(),
                new BooleanValidExecutor(), new EnumValidExecutor(),
                new DomainValidExecutor(), new ArrayValidExecutor()
        };
        for (AbstractValidExecutor executor : executors) {
            injectHandler(executor);
            executor.register();
        }
        strategyNodeUtil = new StrategyNodeUtil();
        injectHandler(strategyNodeUtil);
    }

    private static void injectHandler(Object target) throws Exception {
        Class<?> clazz = target.getClass();
        while (clazz != null) {
            try {
                Field field = clazz.getDeclaredField("validHandler");
                field.setAccessible(true);
                field.set(target, handler);
            } catch (NoSuchFieldException ignored) {
            }
            clazz = clazz.getSuperclass();
        }
    }

    /* ---------- 测试用领域类 ---------- */

    @Data
    public static class Order {
        private String no;
        private Integer amount;
        private Address address;
        private List<Item> items;
        private PayChannel channel;
        private String[] tags;
        private Map<String, String> ext;
        private Object raw;
    }

    @Data
    public static class Address {
        private String city;
        private String zip;
    }

    @Data
    public static class Item {
        private Long skuId;
        private Integer qty;
    }

    public enum PayChannel {APP, H5}

    @Data
    public static class TreeNode {
        private String name;
        private List<TreeNode> children;
    }

    @SuppressWarnings("rawtypes")
    public static class DemoService {
        @Holmes(inStrategyKey = "'inCreateOrder'", outStrategyKey = "'outCreateOrder'", describe = "创建订单")
        public Order create(String bizNo, Order order, List<Item> extra) {
            return order;
        }

        @Holmes(inDefaultStrategyKey = "'inTree'")
        public void saveTree(TreeNode node) {
        }

        @Holmes(inStrategyKey = "'inRaw'", outStrategyKey = "'outRaw'")
        public List raw(List list) {
            return list;
        }

        @Holmes(inStrategyKey = "'in'+#bizNo")
        public String dynamic(String bizNo) {
            return bizNo;
        }
    }

    private static StrategyNode root(List<StrategyNode> roots, String key) {
        return roots.stream().filter(r -> r.getNodeKey().equals(key)).findFirst().orElse(null);
    }

    private static StrategyNode child(StrategyNode parent, String key) {
        return parent.getStrategyNodeList().stream().filter(n -> n.getNodeKey().equals(key)).findFirst().orElse(null);
    }

    /* ---------- 结构生成 ---------- */

    @Test
    public void generatesFullTreeFromMethodSignature() throws Exception {
        List<StrategyNode> roots = strategyNodeUtil.initStrategy(DemoService.class);

        // 动态SpEL key无法静态生成；void方法不生成出参（getMethods顺序不定，按集合比较）
        assertEquals(new java.util.HashSet<>(Arrays.asList("inCreateOrder", "outCreateOrder", "inTree", "inRaw", "outRaw")),
                roots.stream().map(StrategyNode::getNodeKey).collect(java.util.stream.Collectors.toSet()));
        assertEquals(5, roots.size());

        StrategyNode in = root(roots, "inCreateOrder");
        assertEquals(ValueType.ROOT, in.getStrategy().getValueType());
        assertEquals("创建订单", in.getStrategy().getDescription());

        // 三个形参都生成，且 List<Item> 是第三个参数（泛型按参数位解析）
        assertEquals(ValueType.STRING, child(in, "bizNo").getStrategy().getValueType());
        StrategyNode order = child(in, "order");
        assertEquals(ValueType.DOMAIN, order.getStrategy().getValueType());
        StrategyNode extra = child(in, "extra");
        assertEquals(ValueType.ARRAY, extra.getStrategy().getValueType());
        assertEquals(ValueType.DOMAIN, child(extra, "extra").getStrategy().getValueType());
        assertNotNull(child(child(extra, "extra"), "qty"));

        // 未注册到basePackages的嵌套POJO按DOMAIN递归展开
        StrategyNode address = child(order, "address");
        assertEquals(ValueType.DOMAIN, address.getStrategy().getValueType());
        assertNotNull(child(address, "city"));
        assertNotNull(child(address, "zip"));

        // 集合元素规则与父节点同名
        StrategyNode items = child(order, "items");
        assertEquals(ValueType.ARRAY, items.getStrategy().getValueType());
        StrategyNode inner = child(items, "items");
        assertEquals(ValueType.DOMAIN, inner.getStrategy().getValueType());
        assertEquals(ValueType.LONG, child(inner, "skuId").getStrategy().getValueType());

        // 枚举常量自动填入
        StrategyNode channel = child(order, "channel");
        assertEquals(ValueType.ENUM, channel.getStrategy().getValueType());
        Set<String> names = channel.getStrategy().getEnumStrategyList();
        assertTrue(names.contains("APP") && names.contains("H5"));

        // 对象数组支持
        StrategyNode tags = child(order, "tags");
        assertEquals(ValueType.ARRAY, tags.getStrategy().getValueType());
        assertEquals(ValueType.STRING, child(tags, "tags").getStrategy().getValueType());

        // 不支持的类型跳过而不是生成null子节点
        assertNull(child(order, "ext"));
        assertNull(child(order, "raw"));
        assertTrue(order.getStrategyNodeList().stream().noneMatch(java.util.Objects::isNull));

        // 出参：ROOT下挂与策略key同名的DOMAIN
        StrategyNode out = root(roots, "outCreateOrder");
        assertEquals(1, out.getStrategyNodeList().size());
        assertEquals("outCreateOrder", out.getStrategyNodeList().get(0).getNodeKey());
        assertEquals(ValueType.DOMAIN, out.getStrategyNodeList().get(0).getStrategy().getValueType());
    }

    @Test
    public void cutsCyclesAndHandlesRawCollections() throws Exception {
        List<StrategyNode> roots = strategyNodeUtil.initStrategy(DemoService.class);

        // TreeNode.children 循环引用被截断，不栈溢出
        StrategyNode tree = child(root(roots, "inTree"), "node");
        StrategyNode children = child(tree, "children");
        assertEquals(ValueType.ARRAY, children.getStrategy().getValueType());
        assertTrue(children.getStrategyNodeList().isEmpty());

        // 裸List不猜测元素类型
        StrategyNode rawIn = child(root(roots, "inRaw"), "list");
        assertEquals(ValueType.ARRAY, rawIn.getStrategy().getValueType());
        assertTrue(rawIn.getStrategyNodeList().isEmpty());
        assertEquals(ValueType.ARRAY, root(roots, "outRaw").getStrategyNodeList().get(0).getStrategy().getValueType());
    }

    @Test
    public void skeletonHasNoZeroThresholdTraps() throws Exception {
        List<StrategyNode> roots = strategyNodeUtil.initStrategy(DemoService.class);
        // 预热子节点索引缓存后序列化，缓存字段不得泄漏进JSON
        roots.forEach(StrategyNode::childMap);
        String json = JSON.toJSONString(roots);
        assertFalse(json.contains("childMap"));
        assertFalse(json.contains("\"maxLength\":0"));
        assertFalse(json.contains("\"minLength\":0"));

        StrategyNode in = root(roots, "inCreateOrder");
        StrategyNode bizNo = child(in, "bizNo");
        assertNull(bizNo.getStrategy().getMaxLength());
        assertNull(bizNo.getStrategy().getMinLength());
        assertNull(bizNo.getStrategy().getDefaultValue());
        assertEquals(Boolean.FALSE, bizNo.getStrategy().getAllowNull());
        assertEquals(Boolean.TRUE, bizNo.getStrategy().getOpen());
    }

    /* ---------- 生成结果可直接运行 ---------- */

    @Test
    public void generatedTreeValidatesRealObjects() throws Exception {
        List<StrategyNode> roots = strategyNodeUtil.initStrategy(DemoService.class);
        // 模拟Apollo往返：序列化再反序列化
        StrategyNode in = JSON.parseObject(JSON.toJSONString(root(roots, "inCreateOrder")), StrategyNode.class);
        StrategyNode orderNode = child(in, "order");

        Order order = new Order();
        order.setNo("N1");
        order.setAmount(10);
        Address address = new Address();
        address.setCity("SH");
        address.setZip("200000");
        order.setAddress(address);
        Item item = new Item();
        item.setSkuId(1L);
        item.setQty(2);
        order.setItems(Arrays.asList(item));
        order.setChannel(PayChannel.APP);
        order.setTags(new String[]{"a"});

        ValidateResult ok = ValidateResult.getInstance();
        handler.valid(order, orderNode, ok);
        assertTrue(ok.isValid(), ok.getErrorList().toString());
        assertFalse(JSON.toJSONString(in).contains("childMap"));

        // 必填字段为空 → 报错
        order.setNo(null);
        ValidateResult bad = ValidateResult.getInstance();
        handler.valid(order, orderNode, bad);
        assertFalse(bad.isValid());
        assertTrue(bad.getErrorList().stream().anyMatch(e -> e.contains("no参数值为空")));

        // 集合元素内部字段为空 → 报错
        order.setNo("N1");
        item.setQty(null);
        ValidateResult badItem = ValidateResult.getInstance();
        handler.valid(order, orderNode, badItem);
        assertFalse(badItem.isValid());
        assertTrue(badItem.getErrorList().stream().anyMatch(e -> e.contains("qty参数值为空")));
    }
}