package com.dshamc.test;

import com.alibaba.fastjson.JSON;
import com.dshamc.holmes.Holmes;
import com.dshamc.holmes.provider.DubboProviderBootstrap;
import com.dshamc.holmes.provider.executor.HolmesClearingServiceImpl;
import com.dshamc.holmes.StrategyNode;
import com.dshamc.holmes.provider.executor.ValidHandler;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.test.context.junit4.SpringRunner;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Parameter;

@RunWith(SpringRunner.class)
@SpringBootTest(classes = DubboProviderBootstrap.class)
public class BaseTest {

    @Autowired
    private ValidHandler validHandler;

    @Test
    public void test() throws Exception {

        Method[] declaredMethods = HolmesClearingServiceImpl.class.getMethods();


        for (Method declaredMethod : declaredMethods) {


            boolean aPublic = Modifier.isPublic(declaredMethod.getModifiers());

            Holmes holmes = AnnotationUtils.findAnnotation(declaredMethod, Holmes.class);

            if (aPublic && holmes != null) {

                StrategyNode strategyRootNode = new StrategyNode();
                strategyRootNode.setNodeKey(holmes.strategyKey());

                Parameter[] parameters = declaredMethod.getParameters();

                // 形参列表
                for (Parameter parameter : parameters) {

                    StrategyNode strategyNodeParameter = validHandler.initStrategyNode(parameter.getType());
                    strategyRootNode.getStrategyNodeList().add(strategyNodeParameter);
                }

                System.out.println(JSON.toJSONString(strategyRootNode));
            }


        }
    }
}
