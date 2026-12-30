package cn.promptness.holmes.core.utils;

import cn.promptness.holmes.core.executor.HolmesHandler;
import cn.promptness.holmes.core.pojo.Holmes;
import cn.promptness.holmes.core.pojo.Strategy;
import cn.promptness.holmes.core.pojo.StrategyNode;
import cn.promptness.holmes.core.pojo.ValueType;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.StringUtils;
import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.core.ParameterNameDiscoverer;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;

/**
 * cover jdk1.7
 *
 * @author lynn
 * @date 2019/11/13 10:05
 * @since v1.0.0
 */
@Component
public class StrategyNodeUtil {

    public static Map<String, StrategyNode> toMap(List<StrategyNode> strategyNodeList) {


        Map<String, StrategyNode> stringStrategyNodeMap = Maps.newHashMap();

        for (StrategyNode strategyNode : strategyNodeList) {
            stringStrategyNodeMap.put(strategyNode.getNodeKey(), strategyNode);
        }

        return stringStrategyNodeMap;

    }

    @Resource
    private HolmesHandler validHandler;

    private static final ParameterNameDiscoverer discoverer = new DefaultParameterNameDiscoverer();

    public List<StrategyNode> initStrategy(Class<?> clazz) throws Exception {

        Map<String, StrategyNode> rootMap = Maps.newLinkedHashMap();

        for (Method declaredMethod : clazz.getMethods()) {

            if (!Modifier.isPublic(declaredMethod.getModifiers()) || declaredMethod.isBridge() || declaredMethod.isSynthetic()) {
                continue;
            }
            Holmes holmes = AnnotationUtils.findAnnotation(declaredMethod, Holmes.class);
            if (holmes == null) {
                continue;
            }

            String inKey = literalKey(holmes.inStrategyKey(), holmes.inDefaultStrategyKey());
            String outKey = literalKey(holmes.outStrategyKey(), holmes.outDefaultStrategyKey());

            // 入参：key 优先取 inStrategyKey，未配置时回落 inDefaultStrategyKey；动态 SpEL key 无法静态生成
            String[] paraNameArr = discoverer.getParameterNames(declaredMethod);
            if (inKey != null && paraNameArr != null) {
                StrategyNode inRoot = rootMap.computeIfAbsent(inKey, this::getStrategyNode);
                inRoot.getStrategy().setDescription(holmes.describe());

                Class<?>[] parameterTypes = declaredMethod.getParameterTypes();
                Type[] genericParameterTypes = declaredMethod.getGenericParameterTypes();
                for (int i = 0; i < parameterTypes.length; i++) {
                    StrategyNode parameterNode = validHandler.initStrategyNode(paraNameArr[i], parameterTypes[i], genericParameterTypes[i], declaredMethod);
                    if (parameterNode != null && inRoot.getStrategyNodeList().stream().noneMatch(n -> n.getNodeKey().equals(parameterNode.getNodeKey()))) {
                        inRoot.getStrategyNodeList().add(parameterNode);
                    }
                }
            }

            // 出参：void 方法不生成；子节点 key 与策略 key 同名（拦截器约定取第一个子节点）
            Class<?> returnType = declaredMethod.getReturnType();
            if (outKey != null && returnType != void.class && returnType != Void.class) {
                StrategyNode outRoot = rootMap.computeIfAbsent(outKey, this::getStrategyNode);
                outRoot.getStrategy().setDescription(holmes.describe());
                if (outRoot.getStrategyNodeList().isEmpty()) {
                    StrategyNode resultNode = validHandler.initStrategyNode(outKey, returnType, declaredMethod.getGenericReturnType(), declaredMethod);
                    if (resultNode != null) {
                        outRoot.getStrategyNodeList().add(resultNode);
                    }
                }
            }
        }
        return Lists.newArrayList(rootMap.values());
    }

    /**
     * 取字面量策略 key：去掉 SpEL 字符串引号；含 #{} 等动态表达式的 key 返回 null
     */
    private static String literalKey(String... keys) {
        for (String key : keys) {
            if (key == null) {
                continue;
            }
            String trimmed = key.trim();
            if (trimmed.length() >= 2 && trimmed.startsWith("'") && trimmed.endsWith("'")) {
                trimmed = trimmed.substring(1, trimmed.length() - 1);
            }
            if (!trimmed.isEmpty() && !trimmed.contains("#") && !trimmed.contains("'")) {
                return trimmed;
            }
        }
        return null;
    }

    private StrategyNode getStrategyNode(String strategyKey) {
        Strategy strategy = new Strategy();
        strategy.setDescription(StringUtils.EMPTY);
        strategy.setEnumStrategyList(null);
        strategy.setSpElExpressionList(null);
        strategy.setOpen(Boolean.TRUE);
        strategy.setValueType(ValueType.ROOT);

        StrategyNode strategyRootNode = new StrategyNode();
        strategyRootNode.setNodeKey(strategyKey);
        strategyRootNode.setStrategy(strategy);
        return strategyRootNode;
    }

}
