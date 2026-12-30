package cn.promptness.holmes.core.executor;

import cn.promptness.holmes.core.pojo.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.lang.reflect.*;
import java.util.Collection;
import java.util.Objects;

/**
 * 数组校验器
 *
 * @author lynn
 * @date 2019/12/9 11:37
 * @since v1.0.0
 */
@Component
public class ArrayValidExecutor extends AbstractValidExecutor {


    @Resource
    private HolmesHandler validHandler;

    @Override
    public void valid(Object param, StrategyNode strategyNode, ValidateResult validateResult) throws Exception {

        // 前置校验
        if (super.preValid(param, strategyNode, validateResult)) {
            return;
        }

        Strategy strategy = strategyNode.getStrategy();
        int size = sizeOf(param);

        // 校验集合大小
        if (strategy.getMinLength() != null) {
            validateResult.isTrueError(size >= strategy.getMinLength(),
                    "%s集合最小容量不合法", strategyNode.getNodeKey()
            );
        }
        if (strategy.getMaxLength() != null) {
            validateResult.isTrueError(size <= strategy.getMaxLength(),
                    "%s集合最大容量不合法", strategyNode.getNodeKey()
            );
        }

        // 校验SpEl 表达式
        super.spElExpressionValid(param, strategyNode, validateResult);

        //告警范围校验
        this.alarm(param, strategyNode, validateResult);

        // 内部范型对象的规则（同名子节点），未配置则跳过元素校验
        StrategyNode innerStrategyNode = strategyNode.childMap().get(strategyNode.getNodeKey());
        if (innerStrategyNode == null) {
            return;
        }
        if (param.getClass().isArray()) {
            int length = Array.getLength(param);
            for (int i = 0; i < length; i++) {
                validHandler.valid(Array.get(param, i), innerStrategyNode, validateResult);
            }
        } else {
            for (Object element : (Collection<?>) param) {
                validHandler.valid(element, innerStrategyNode, validateResult);
            }
        }

    }


    @Override
    ValueType getValueType() {
        return ValueType.ARRAY;
    }

    @Override
    public StrategyNode initStrategyNode(String strategyKey, Class<?> type, AccessibleObject accessibleObject) throws Exception {
        return initStrategyNode(strategyKey, type, type, accessibleObject);
    }

    @Override
    public StrategyNode initStrategyNode(String strategyKey, Class<?> type, Type genericType, AccessibleObject accessibleObject) throws Exception {

        Alarm alarm = new Alarm();
        alarm.setAllowNull(Boolean.FALSE);
        alarm.setEnumStrategyList(null);
        alarm.setOpen(Boolean.TRUE);

        // 骨架不预设容量上下限（0 是真实上限，会拒绝一切非空集合），留空表示不限制
        Strategy strategy = new Strategy();
        strategy.setEnumStrategyList(null);
        strategy.setOpen(Boolean.TRUE);
        strategy.setValueType(getValueType());
        strategy.setDescription(StringUtils.EMPTY);
        strategy.setAllowNull(Boolean.FALSE);
        strategy.setAlarm(alarm);


        StrategyNode strategyNode = new StrategyNode();
        strategyNode.setNodeKey(strategyKey);
        strategyNode.setStrategy(strategy);


        // 解析集合元素类型：数组取分量类型；List / Set 取声明处泛型；裸集合 / 通配符无法确定则不生成元素规则
        Type elementType = resolveElementType(type, genericType);
        Class<?> elementClass = rawClass(elementType);
        if (elementClass != null) {
            StrategyNode innerStrategyNode = validHandler.initStrategyNode(strategyKey, elementClass, elementType, accessibleObject);
            if (innerStrategyNode != null) {
                strategyNode.getStrategyNodeList().add(innerStrategyNode);
            }
        }

        return strategyNode;
    }

    private static Type resolveElementType(Class<?> type, Type genericType) {
        if (type.isArray()) {
            return type.getComponentType();
        }
        if (genericType instanceof ParameterizedType) {
            Type arg = ((ParameterizedType) genericType).getActualTypeArguments()[0];
            if (arg instanceof WildcardType) {
                Type[] upper = ((WildcardType) arg).getUpperBounds();
                return upper.length > 0 ? upper[0] : null;
            }
            return arg;
        }
        return null;
    }

    private static Class<?> rawClass(Type type) {
        if (type instanceof Class) {
            return (Class<?>) type;
        }
        if (type instanceof ParameterizedType) {
            return rawClass(((ParameterizedType) type).getRawType());
        }
        if (type instanceof GenericArrayType) {
            Class<?> component = rawClass(((GenericArrayType) type).getGenericComponentType());
            return component == null ? null : java.lang.reflect.Array.newInstance(component, 0).getClass();
        }
        return null;
    }

    private static int sizeOf(Object param) {
        return param.getClass().isArray() ? Array.getLength(param) : ((Collection<?>) param).size();
    }

    @Override
    protected void alarm(Object param, StrategyNode strategyNode, ValidateResult validateResult) {

        Alarm alarm = strategyNode.getStrategy().getAlarm();

        // 告警规则未配置 或者 告警规则未打开
        if (null == alarm || Objects.equals(alarm.getOpen(), Boolean.FALSE)) {
            return;
        }

        int size = sizeOf(param);

        // 校验集合大小
        if (alarm.getMinLength() != null) {
            validateResult.isTrueAlarm(size >= alarm.getMinLength(),
                    "%s集合最小容量告警", strategyNode.getNodeKey()
            );
        }
        if (alarm.getMaxLength() != null) {
            validateResult.isTrueAlarm(size <= alarm.getMaxLength(),
                    "%s集合最大容量告警", strategyNode.getNodeKey()
            );
        }

        // 校验SpEl 表达式
        super.spElExpressionAlarm(param, strategyNode, validateResult);
    }
}
