package cn.promptness.holmes.core.executor;

import cn.promptness.holmes.core.pojo.*;
import cn.promptness.holmes.core.utils.StrategyNodeUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.lang.reflect.AccessibleObject;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Component
public class DomainValidExecutor extends AbstractValidExecutor {


    @Resource
    private HolmesHandler validHandler;


    @Override
    public void valid(Object param, StrategyNode strategyNode, ValidateResult validateResult) throws Exception {

        if (super.preValid(param, strategyNode, validateResult)) {
            return;
        }

        super.spElExpressionValid(param, strategyNode, validateResult);

        this.alarm(param, strategyNode, validateResult);

        List<StrategyNode> strategyNodeList = strategyNode.getStrategyNodeList();
        Map<String, StrategyNode> stringStrategyNodeMap = StrategyNodeUtil.toMap(strategyNodeList);

        Field[] declaredFields = getAllFields(param.getClass());

        for (Field declaredField : declaredFields) {

            //静态成员变量 可能存在Slf4j的logger 静态成员变量
            boolean isStatic = Modifier.isStatic(declaredField.getModifiers());
            if (isStatic) {
                continue;
            }

            // 属性值
            boolean accessible = declaredField.isAccessible();
            declaredField.setAccessible(Boolean.TRUE);
            Object subParam = declaredField.get(param);
            declaredField.setAccessible(accessible);

            // 子属性规则
            StrategyNode subStrategyNode = stringStrategyNodeMap.get(declaredField.getName());

            // 校验
            validHandler.valid(subParam, subStrategyNode, validateResult);
        }


    }


    @Override
    ValueType getValueType() {
        return ValueType.DOMAIN;
    }

    @Override
    public StrategyNode initStrategyNode(String strategyKey, Class<?> type, AccessibleObject accessibleObject) throws Exception {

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


        // 检验构建子节点
        Class<?> clazz = this.getClass().getClassLoader().loadClass(type.getName());

        Field[] declaredFields = getAllFields(clazz);

        for (Field declaredField : declaredFields) {
            boolean isStatic = Modifier.isStatic(declaredField.getModifiers());
            if (isStatic) {
                continue;
            }
            StrategyNode fieldStrategyNode = validHandler.initStrategyNode(declaredField.getName(), declaredField.getType(), declaredField);
            strategyNode.getStrategyNodeList().add(fieldStrategyNode);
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
     * 获取类及其所有父类的字段（不包含Object）
     */
    private static Field[] getAllFields(Class<?> clazz) {
        List<Field> fields = new ArrayList<>();
        while (clazz != null && clazz != Object.class) {
            fields.addAll(Arrays.asList(clazz.getDeclaredFields()));
            clazz = clazz.getSuperclass();
        }
        return fields.toArray(new Field[0]);
    }
}
