package cn.promptness.holmes.core.executor;

import cn.promptness.holmes.core.pojo.*;
import cn.promptness.holmes.core.utils.StrategyNodeUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.lang.reflect.*;
import java.util.Collection;
import java.util.List;
import java.util.Map;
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

        Collection listParam = (Collection) param;

        // 当前节点规则
        Strategy strategy = strategyNode.getStrategy();

        // 校验集合大小
        if (strategy.getMinLength() != null) {
            validateResult.isTrueError(listParam.size() >= strategy.getMinLength(),
                    String.format("%s集合最小容量不合法", strategyNode.getNodeKey())
            );
        }
        if (strategy.getMaxLength() != null) {
            validateResult.isTrueError(listParam.size() <= strategy.getMaxLength(),
                    String.format("%s集合最大容量不合法", strategyNode.getNodeKey())
            );
        }

        // 校验SpEl 表达式
        super.spElExpressionValid(param, strategyNode, validateResult);

        //告警范围校验
        this.alarm(param, strategyNode, validateResult);

        // 内部范型对象的规则
        List<StrategyNode> strategyNodeList = strategyNode.getStrategyNodeList();

        Map<String, StrategyNode> stringStrategyNodeMap = StrategyNodeUtil.toMap(strategyNodeList);
        for (Object object : listParam) {
            StrategyNode childrenStrategyNode = stringStrategyNodeMap.get(strategyNode.getNodeKey());
            validHandler.valid(object, childrenStrategyNode, validateResult);
        }

    }


    @Override
    ValueType getValueType() {
        return ValueType.ARRAY;
    }

    @Override
    public StrategyNode initStrategyNode(String strategyKey, Class<?> type, AccessibleObject accessibleObject) throws Exception {

        // 获取list中的泛型类型  2019/11/5 多个泛型待优化
        Class<?> clazz;
        if (accessibleObject instanceof Field) {
            Type genericType = ((Field) accessibleObject).getGenericType();
            ParameterizedType pt = (ParameterizedType) genericType;
            clazz = (Class<?>) pt.getActualTypeArguments()[0];
        } else {
            Type genericParameterType = ((Method) accessibleObject).getGenericParameterTypes()[0];
            if (genericParameterType instanceof ParameterizedType) {
                Type actualTypeArgument = ((ParameterizedType) genericParameterType).getActualTypeArguments()[0];
                clazz = (Class<?>) actualTypeArgument;
            } else {
                clazz = (Class<?>) genericParameterType;
            }
        }


        Alarm alarm = new Alarm();
        alarm.setAllowNull(Boolean.FALSE);
        alarm.setEnumStrategyList(null);
        alarm.setOpen(Boolean.TRUE);
        alarm.setMinLength(0L);
        alarm.setMaxLength(0L);


        Strategy strategy = new Strategy();
        strategy.setEnumStrategyList(null);
        strategy.setOpen(Boolean.TRUE);
        strategy.setValueType(getValueType());
        strategy.setDescription(StringUtils.EMPTY);
        strategy.setMinLength(0L);
        strategy.setMaxLength(0L);
        strategy.setAllowNull(Boolean.FALSE);
        strategy.setAlarm(alarm);


        StrategyNode strategyNode = new StrategyNode();
        strategyNode.setNodeKey(strategyKey);
        strategyNode.setStrategy(strategy);


        // 初始化集合中 值的校验规则
        StrategyNode innerStrategyNode = validHandler.initStrategyNode(strategyKey, clazz, accessibleObject);
        strategyNode.getStrategyNodeList().add(innerStrategyNode);


        return strategyNode;
    }

    @Override
    protected void alarm(Object param, StrategyNode strategyNode, ValidateResult validateResult) {

        Alarm alarm = strategyNode.getStrategy().getAlarm();

        // 告警规则未配置 活着 告警规则未打开
        if (null == alarm || Objects.equals(alarm.getOpen(), Boolean.FALSE)) {
            return;
        }

        Collection listParam = (Collection) param;

        // 校验集合大小
        if (alarm.getMinLength() != null) {
            validateResult.isTrueAlarm(listParam.size() >= alarm.getMinLength(),
                    String.format("%s集合最小容量告警", strategyNode.getNodeKey())
            );
        }
        if (alarm.getMaxLength() != null) {
            validateResult.isTrueAlarm(listParam.size() <= alarm.getMaxLength(),
                    String.format("%s集合最大容量告警", strategyNode.getNodeKey())
            );
        }

        // 校验SpEl 表达式
        super.spElExpressionAlarm(param, strategyNode, validateResult);
    }
}
