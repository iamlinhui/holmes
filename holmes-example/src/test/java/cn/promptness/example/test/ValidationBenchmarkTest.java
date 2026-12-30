package cn.promptness.example.test;

import cn.promptness.holmes.core.executor.*;
import cn.promptness.holmes.core.pojo.Holmes;
import cn.promptness.holmes.core.pojo.StrategyNode;
import cn.promptness.holmes.core.pojo.ValidateResult;
import cn.promptness.holmes.core.utils.SpElUtil;
import cn.promptness.holmes.core.utils.StrategyNodeUtil;
import lombok.Data;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 校验热路径吞吐基准（手工装配，不启动容器）
 */
public class ValidationBenchmarkTest {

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

    @Data
    public static class Order {
        private String no;
        private Integer amount;
        private Address address;
        private List<Item> items;
        private String[] tags;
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

    public static class DemoService {
        @Holmes(inStrategyKey = "'inBench'")
        public Order create(Order order) {
            return order;
        }
    }

    private static Order sample() {
        Order order = new Order();
        order.setNo("N123456");
        order.setAmount(10);
        Address address = new Address();
        address.setCity("SH");
        address.setZip("200000");
        order.setAddress(address);
        Item item = new Item();
        item.setSkuId(1L);
        item.setQty(2);
        order.setItems(Arrays.asList(item));
        order.setTags(new String[]{"a", "b"});
        return order;
    }

    private static long bench(int warmup, int rounds, Runnable task) {
        for (int i = 0; i < warmup; i++) {
            task.run();
        }
        long start = System.nanoTime();
        for (int i = 0; i < rounds; i++) {
            task.run();
        }
        return (System.nanoTime() - start) / rounds;
    }

    @Test
    public void benchmarkHotPaths() throws Exception {
        List<StrategyNode> roots = strategyNodeUtil.initStrategy(DemoService.class);
        StrategyNode root = roots.get(0);
        final StrategyNode orderNode = root.getStrategyNodeList().get(0);
        final Order order = sample();

        // A: 完整DOMAIN树校验（嵌套对象+集合+数组）
        long nsA = bench(20_000, 100_000, () -> {
            ValidateResult result = ValidateResult.getInstance();
            try {
                handler.valid(order, orderNode, result);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            if (!result.isValid()) {
                throw new IllegalStateException(result.toString());
            }
        });

        // B: 带正则的字符串节点校验
        orderNode.getStrategyNodeList().stream()
                .filter(n -> n.getNodeKey().equals("no")).findFirst().get()
                .getStrategy().setPattern("N\\d{6}");
        long nsB = bench(20_000, 100_000, () -> {
            ValidateResult result = ValidateResult.getInstance();
            try {
                handler.valid(order, orderNode, result);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            if (!result.isValid()) {
                throw new IllegalStateException(result.toString());
            }
        });

        // C: 字面量策略key的SpEL解析
        Method method = DemoService.class.getMethod("create", Order.class);
        Object[] args = {order};
        long nsC = bench(20_000, 200_000, () -> {
            String key = SpElUtil.parse("'inBench'", method, args, String.class);
            if (!"inBench".equals(key)) {
                throw new IllegalStateException(key);
            }
        });

        // A复测：JIT充分预热后的稳态吞吐（首轮A含编译爬坡，偏保守）
        orderNode.getStrategyNodeList().stream()
                .filter(n -> n.getNodeKey().equals("no")).findFirst().get()
                .getStrategy().setPattern(null);
        long nsA2 = bench(20_000, 100_000, () -> {
            ValidateResult result = ValidateResult.getInstance();
            try {
                handler.valid(order, orderNode, result);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            if (!result.isValid()) {
                throw new IllegalStateException(result.toString());
            }
        });

        System.out.printf("[Holmes基准] A树校验 %d ns/op (%.0f ops/s) | B含正则 %d ns/op (%.0f ops/s) | C策略key解析 %d ns/op (%.0f ops/s) | A稳态复测 %d ns/op (%.0f ops/s)%n",
                nsA, 1e9 / nsA, nsB, 1e9 / nsB, nsC, 1e9 / nsC, nsA2, 1e9 / nsA2);
        assertTrue(nsA > 0 && nsB > 0 && nsC > 0 && nsA2 > 0);
    }
}