package com.dshamc.holmes.core.executor;

import com.dshamc.holmes.core.pojo.Strategy;
import com.dshamc.holmes.core.pojo.StrategyNode;
import com.dshamc.holmes.core.pojo.ValidateResult;
import com.dshamc.holmes.core.pojo.ValueType;
import com.dshamc.holmes.core.utils.SpElUtil;
import com.google.common.collect.ImmutableMap;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.lang.reflect.AccessibleObject;
import java.util.List;
import java.util.Objects;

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
     * 前置校验是否能为空 当前节点开关是否打开
     *
     * @param param          节点参数
     * @param strategyNode   节点校验策略
     * @param validateResult
     * @return 是否跳过
     */
    public boolean preValid(Object param, StrategyNode strategyNode, ValidateResult validateResult) {
        // 当前节点的校验规则
        Strategy strategy = strategyNode.getStrategy();

        // 开关是否打开
        if (!Objects.equals(Boolean.TRUE, strategy.getOpen())) {
            return true;
        }
        // 规则允许为空 && 参数值也是空
        if (Objects.equals(Boolean.TRUE, strategy.getAllowNull()) && Objects.isNull(param)) {
            return true;
        }

        // 规则允许为空 && 参数值是默认值
        if (Objects.equals(Boolean.TRUE, strategy.getAllowNull()) && Objects.equals(param,strategy.getDefaultValue())) {
            return true;
        }

        validateResult.notNullError(param, String.format("%s参数值为空！", strategyNode.getNodeKey()));

        return false;
    }


    /**
     * SpEl表达式校验
     *
     * @param param          参数
     * @param strategyNode   节点规则
     * @param validateResult
     * @author lynn
     * @date 2019/11/7 15:44
     * @since v1.0.0
     */
    public void spElExpressionValid(Object param, StrategyNode strategyNode, ValidateResult validateResult) {

        Strategy strategy = strategyNode.getStrategy();

        // 校验SpEl 表达式
        List<String> spElExpressionList = strategy.getSpElExpressionList();
        for (String spElExpression : spElExpressionList) {
            // eg : 校验期数的 #cusExpectRepays?.size() eq #cusExpectRepays.?[loanTerm eq #cusExpectRepays?.size()].size()
            Boolean result = SpElUtil.parse(spElExpression, ImmutableMap.of(strategyNode.getNodeKey(), param), Boolean.class);
            validateResult.isTrueError(result, String.format("[%s]SpEl[%s]校验不通过!!!", strategyNode.getNodeKey(), spElExpression));
        }
    }
}
