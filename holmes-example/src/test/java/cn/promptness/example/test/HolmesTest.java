package cn.promptness.example.test;


import cn.promptness.example.BookApplication;
import cn.promptness.example.service.impl.BookServiceImpl;
import cn.promptness.holmes.core.executor.HolmesHandler;
import cn.promptness.holmes.core.pojo.Holmes;
import cn.promptness.holmes.core.pojo.Strategy;
import cn.promptness.holmes.core.pojo.StrategyNode;
import cn.promptness.holmes.core.pojo.ValueType;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.LocalVariableTableParameterNameDiscoverer;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import javax.annotation.Resource;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

@RunWith(SpringJUnit4ClassRunner.class)
@SpringBootTest(classes = BookApplication.class)
public class HolmesTest {

    @Resource
    private HolmesHandler validHandler;

    LocalVariableTableParameterNameDiscoverer discoverer = new LocalVariableTableParameterNameDiscoverer();


    @Test
    public void testHolmes() throws Exception {

        Method[] declaredMethods = BookServiceImpl.class.getMethods();

        for (Method declaredMethod : declaredMethods) {

            boolean isPublic = Modifier.isPublic(declaredMethod.getModifiers());
            Holmes holmes = AnnotationUtils.findAnnotation(declaredMethod, Holmes.class);

            if (isPublic && holmes != null) {

                StrategyNode inStrategyRootNode = getStrategyNode(holmes.inStrategyKey().replace("'",""));

                //Parameter[] parameters = declaredMethod.getParameters(); jdk1.8  parameters[i].getType()
                Class<?>[] parameterTypes = declaredMethod.getParameterTypes();
                String[] paraNameArr = discoverer.getParameterNames(declaredMethod);

                // 形参列表
                for (int i = 0; i < parameterTypes.length; i++) {
                    StrategyNode strategyNodeParameter = validHandler.initStrategyNode(paraNameArr[i], parameterTypes[i], declaredMethod);
                    inStrategyRootNode.getStrategyNodeList().add(strategyNodeParameter);
                }

                System.out.println(JSON.toJSONString(inStrategyRootNode));


                Class<?> returnType = declaredMethod.getReturnType();
                StrategyNode outStrategyRootNode = getStrategyNode(holmes.outStrategyKey().replace("'",""));
                StrategyNode strategyNodeParameter = validHandler.initStrategyNode(holmes.outStrategyKey().replace("'",""),returnType, declaredMethod);
                outStrategyRootNode.getStrategyNodeList().add(strategyNodeParameter);
                System.out.println(JSON.toJSONString(outStrategyRootNode));

            }
        }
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
