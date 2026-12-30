package cn.promptness.holmes.core.executor;

import cn.promptness.holmes.core.pojo.*;
import cn.promptness.holmes.core.utils.SpElUtil;
import com.google.common.collect.ImmutableMap;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.lang.reflect.AccessibleObject;
import java.util.Objects;
import java.util.Set;

/**
 * 执行器
 *
 * @author lynn
 * @date 2019/11/7 15:45
 * @since v1.0.0
 */
public abstract class AbstractValidExecutor {

    @Resource
    private HolmesHandler validHandler;

    @PostConstruct
    public void register() {
        validHandler.register(getValueType(), this);
    }

    /**
     * 执行器类型
     *
     * @return ValueType
     * @author lynn
     * @date 2019/11/7 15:47
     * @since v1.0.0
     */
    abstract ValueType getValueType();

    /**
     * 校验
     *
     * @param param          节点参数
     * @param strategyNode   节点校验策略
     * @param validateResult
     * @throws Exception exp
     * @author lynn
     * @date 2019/11/7 15:47
     * @since v1.0.0
     */
    public abstract void valid(Object param, StrategyNode strategyNode, ValidateResult validateResult) throws Exception;

    /**
     * 初始化规则
     *
     * @throws Exception exp
     * @author lynn
     * @date 2019/11/7 15:47
     * @since v1.0.0
     */
    public abstract StrategyNode initStrategyNode(String strategyKey, Class<?> type, AccessibleObject accessibleObject) throws Exception;

    /**
     * 初始化规则（携带泛型信息，集合 / 嵌套对象生成时需要）
     *
     * @param strategyKey      节点 key
     * @param type             节点类型（集合为 List / Set / 数组本身）
     * @param genericType      声明处的泛型类型，如 List&lt;Item&gt;、字段 / 形参 / 返回值的完整类型
     * @param accessibleObject 声明处对象（Field / Method）
     */
    public StrategyNode initStrategyNode(String strategyKey, Class<?> type, java.lang.reflect.Type genericType, AccessibleObject accessibleObject) throws Exception {
        return initStrategyNode(strategyKey, type, accessibleObject);
    }


    /**
     * 前置校验是否能为空 当前节点开关是否打开
     *
     * @param param          节点参数
     * @param strategyNode   节点校验策略
     * @param validateResult
     * @return 是否跳过
     */
    private boolean preValid0(Object param, StrategyNode strategyNode, ValidateResult validateResult) {
        // 当前节点的校验规则
        Strategy strategy = strategyNode.getStrategy();

        // 开关是否打开
        if (!Objects.equals(Boolean.TRUE, strategy.getOpen())) {
            return true;
        }
        // 规则允许为空 && 参数值也是空
        if (Objects.equals(Boolean.TRUE, strategy.getAllowNull()) && param == null) {
            return true;
        }

        // 规则允许为空 && 参数值是默认值
        if (Objects.equals(Boolean.TRUE, strategy.getAllowNull()) && Objects.equals(param, getDefaultValue(strategy))) {
            return true;
        }

        validateResult.notNullError(param, "%s参数值为空！", strategyNode.getNodeKey());

        return param == null;
    }

    /**
     * 前置校验是否能为空 当前节点开关是否打开
     *
     * @param param          节点参数
     * @param strategyNode   节点校验策略
     * @param validateResult
     * @author lynn
     * @date 2019/12/25 17:25
     * @since v1.0.0
     */
    public boolean preValid(Object param, StrategyNode strategyNode, ValidateResult validateResult) {

        boolean isReturn = preValid0(param, strategyNode, validateResult);

        Alarm alarm = strategyNode.getStrategy().getAlarm();
        if (alarm != null && Objects.equals(Boolean.TRUE, alarm.getOpen()) && Objects.equals(alarm.getAllowNull(), Boolean.FALSE)) {
            validateResult.notNullAlarm(param, "%s参数值为空！", strategyNode.getNodeKey());
        }

        return isReturn;
    }


    /**
     * SpEl表达式校验
     *
     * @param param          参数
     * @param strategyNode   节点规则
     * @param validateResult 校验结果收集器
     * @author lynn
     * @date 2019/11/7 15:44
     * @since v1.0.0
     */
    public void spElExpressionValid(Object param, StrategyNode strategyNode, ValidateResult validateResult) {

        Strategy strategy = strategyNode.getStrategy();

        Set<String> spElExpressionList = strategy.getSpElExpressionList();
        if (spElExpressionList == null || spElExpressionList.isEmpty()) {
            return;
        }

        // SpEl 校验的结果收集器 为了解决 校验报告 堆放的问题
        ValidateResult newValidateResult = new ValidateResult();

        // 校验SpEl 表达式
        for (String spElExpression : spElExpressionList) {
            // eg : 校验期数的 #param?.size() eq #param.?[loanTerm eq #param?.size()].size()
            Boolean result = SpElUtil.parse(spElExpression, ImmutableMap.of("param", param, "validateResult", newValidateResult), Boolean.class);
            validateResult.isTrueError(result, "[%s]SpEl[%s]校验不通过!!!", strategyNode.getNodeKey(), spElExpression);
        }

        // 将收集的结果放到最终结果收集器中
        validateResult.getErrorList().addAll(newValidateResult.getAlarmList());
        validateResult.getErrorList().addAll(newValidateResult.getErrorList());

    }

    /**
     * SpEl表达式校验
     *
     * @param param          参数
     * @param strategyNode   节点规则
     * @param validateResult 校验结果收集器
     * @author lynn
     * @date 2019/12/6 15:55
     * @since v1.0.0
     */
    public void spElExpressionAlarm(Object param, StrategyNode strategyNode, ValidateResult validateResult) {

        Alarm alarm = strategyNode.getStrategy().getAlarm();
        if (alarm == null) {
            return;
        }

        // 校验SpEl 表达式
        Set<String> spElExpressionList = alarm.getSpElExpressionList();
        if (spElExpressionList == null || spElExpressionList.isEmpty()) {
            return;
        }

        // SpEl 校验的结果收集器 为了解决 校验报告 堆放的问题
        ValidateResult newValidateResult = new ValidateResult();

        for (String spElExpression : spElExpressionList) {
            // eg : 校验期数的 #param?.size() eq #param.?[loanTerm eq #param?.size()].size()
            Boolean result = SpElUtil.parse(spElExpression, ImmutableMap.of("param", param, "validateResult", newValidateResult), Boolean.class);
            validateResult.isTrueAlarm(result, "[%s]SpEl[%s]校验不通过!!!", strategyNode.getNodeKey(), spElExpression);
        }

        // 将收集的结果放到最终结果收集器中
        validateResult.getAlarmList().addAll(newValidateResult.getAlarmList());
        validateResult.getAlarmList().addAll(newValidateResult.getErrorList());

    }

    /**
     * 数值范围校验 告警校验
     *
     * @param param          当前节点参数
     * @param strategyNode   当前节点规则
     * @param validateResult 校验结果收集器
     * @author lynn
     * @date 2019/12/6 14:46
     * @since v1.0.0
     */
    protected abstract void alarm(Object param, StrategyNode strategyNode, ValidateResult validateResult);

    /**
     * 获取当前校验节点的默认值  notice：enumerate和domain和array类型不适用
     *
     * @param strategy 校验节点
     * @return 默认值
     * @author lynn
     * @date 2020/4/1 14:13
     * @since v1.0.0
     */
    protected Object getDefaultValue(Strategy strategy) {
        return strategy.getDefaultValue();
    }

}
