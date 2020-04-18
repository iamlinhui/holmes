### 参数校验模块说明


##### 注意点:
1. 如果上一层级是Array类型的校验节点,那么下一层级的nodeKey

2. 非root校验节点 自定义SpEl表达式时,当前节点的值统一key为"param" 
   - eg:`#param.firstRepayDate > #param.paymentTime`
   
3. root节点自定义校验时,自定义校验的方法名的形参列表命名得和切面的方法中形参列表命名一致,其中返回值统一为"result"
    - eg:`T(cn.promptness.holmes.core.check.CapitalExpectRepayCheck).check(#expectCalcDetail,#result,#validateResult)`

4. 规则的模版生成可以使用`cn.promptness.holmes.core.utils.StrategyNodeUtil.initStrategy`