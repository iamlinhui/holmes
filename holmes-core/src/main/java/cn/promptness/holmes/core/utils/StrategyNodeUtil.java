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

        List<StrategyNode> strategyList = Lists.newArrayList();

        Method[] declaredMethods = clazz.getMethods();

        for (Method declaredMethod : declaredMethods) {

            boolean isPublic = Modifier.isPublic(declaredMethod.getModifiers());
            Holmes holmes = AnnotationUtils.findAnnotation(declaredMethod, Holmes.class);

            if (isPublic && holmes != null) {

                StrategyNode inStrategyRootNode = getStrategyNode(holmes.inDefaultStrategyKey().replace("'", ""));

                //Parameter[] parameters = declaredMethod.getParameters(); jdk1.8  parameters[i].getType()
                Class<?>[] parameterTypes = declaredMethod.getParameterTypes();
                String[] paraNameArr = discoverer.getParameterNames(declaredMethod);
                if (paraNameArr == null) {
                    continue;
                }

                // 形参列表
                for (int i = 0; i < parameterTypes.length; i++) {
                    StrategyNode strategyNodeParameter = validHandler.initStrategyNode(paraNameArr[i], parameterTypes[i], declaredMethod);
                    inStrategyRootNode.getStrategyNodeList().add(strategyNodeParameter);
                }
                strategyList.add(inStrategyRootNode);

                Class<?> returnType = declaredMethod.getReturnType();
                StrategyNode outStrategyRootNode = getStrategyNode(holmes.outDefaultStrategyKey().replace("'", ""));
                StrategyNode strategyNodeParameter = validHandler.initStrategyNode(holmes.outDefaultStrategyKey().replace("'", ""), returnType, declaredMethod);
                outStrategyRootNode.getStrategyNodeList().add(strategyNodeParameter);
                strategyList.add(outStrategyRootNode);
            }
        }
        return strategyList;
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
