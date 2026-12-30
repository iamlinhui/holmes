package cn.promptness.holmes.core.executor;

import cn.promptness.holmes.core.pojo.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.lang.reflect.AccessibleObject;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class DomainValidExecutor extends AbstractValidExecutor {


    @Resource
    private HolmesHandler validHandler;

    private static final Map<Class<?>, Field[]> FIELD_CACHE = new ConcurrentHashMap<>();


    @Override
    public void valid(Object param, StrategyNode strategyNode, ValidateResult validateResult) throws Exception {

        if (super.preValid(param, strategyNode, validateResult)) {
            return;
        }

        super.spElExpressionValid(param, strategyNode, validateResult);

        this.alarm(param, strategyNode, validateResult);

        Map<String, StrategyNode> childMap = strategyNode.childMap();

        for (Field field : instanceFields(param.getClass())) {
            // 子属性规则（未配置的属性跳过）
            StrategyNode subStrategyNode = childMap.get(field.getName());
            if (subStrategyNode == null) {
                continue;
            }
            validHandler.valid(field.get(param), subStrategyNode, validateResult);
        }

    }


    @Override
    ValueType getValueType() {
        return ValueType.DOMAIN;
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


        // 当前节点的校验规则
        Strategy strategy = new Strategy();
        strategy.setEnumStrategyList(null);
        strategy.setOpen(Boolean.TRUE);
        strategy.setValueType(getValueType());
        strategy.setDescription(StringUtils.EMPTY);
        strategy.setAllowNull(Boolean.FALSE);
        strategy.setAlarm(alarm);


        // 当前节点
        StrategyNode strategyNode = new StrategyNode();
        strategyNode.setNodeKey(strategyKey);
        strategyNode.setStrategy(strategy);


        // 递归构建子节点（含父类字段；不支持的类型返回 null 直接跳过）
        for (Field declaredField : instanceFields(type)) {
            StrategyNode fieldStrategyNode = validHandler.initStrategyNode(declaredField.getName(), declaredField.getType(), declaredField.getGenericType(), declaredField);
            if (fieldStrategyNode != null) {
                strategyNode.getStrategyNodeList().add(fieldStrategyNode);
            }
        }

        return strategyNode;
    }

    @Override
    protected void alarm(Object param, StrategyNode strategyNode, ValidateResult validateResult) {

        Alarm alarm = strategyNode.getStrategy().getAlarm();

        // 告警规则未配置 或者 告警规则未打开
        if (null == alarm || Objects.equals(alarm.getOpen(), Boolean.FALSE)) {
            return;
        }

        // 校验SpEl 表达式
        super.spElExpressionAlarm(param, strategyNode, validateResult);
    }

    /**
     * 类及其父类的实例字段（不含Object），按类缓存并预先开放访问，校验期不再反射扫描
     */
    private static Field[] instanceFields(Class<?> clazz) {
        return FIELD_CACHE.computeIfAbsent(clazz, c -> {
            List<Field> fields = new ArrayList<>();
            while (c != null && c != Object.class) {
                for (Field field : c.getDeclaredFields()) {
                    // 静态成员变量 可能存在Slf4j的logger
                    if (Modifier.isStatic(field.getModifiers()) || field.isSynthetic()) {
                        continue;
                    }
                    field.setAccessible(true);
                    fields.add(field);
                }
                c = c.getSuperclass();
            }
            return fields.toArray(new Field[0]);
        });
    }
}
