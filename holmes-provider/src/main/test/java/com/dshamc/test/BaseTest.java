package com.dshamc.test;

import com.alibaba.fastjson.JSON;
import com.dshamc.holmes.Holmes;
import com.dshamc.holmes.StrategyNode;
import com.dshamc.holmes.provider.DubboProviderBootstrap;
import com.dshamc.holmes.provider.executor.HolmesClearingServiceImpl;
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
                    StrategyNode strategyNodeParameter = validHandler.initStrategyNode(parameter.getType().getTypeName(), parameter.getType(), declaredMethod);
                    strategyRootNode.getStrategyNodeList().add(strategyNodeParameter);
                }

                System.out.println(JSON.toJSONString(strategyRootNode));
            }


        }
    }


    private String strategy = "{\"nodeKey\":\"inExpectCalc\",\"strategyNodeList\":[{\"nodeKey\":\"com.dshamc.cia.clearing.domain.ExpectCalcDetail\",\"strategy\":{\"allowNull\":false,\"description\":\"\",\"enumStrategyList\":[],\"open\":true,\"spElExpressionList\":[],\"valueType\":\"DOMAIN\"},\"strategyNodeList\":[{\"nodeKey\":\"order\",\"strategy\":{\"allowNull\":false,\"description\":\"\",\"enumStrategyList\":[],\"open\":true,\"spElExpressionList\":[],\"valueType\":\"DOMAIN\"},\"strategyNodeList\":[{\"nodeKey\":\"loanChannelId\",\"strategy\":{\"allowNull\":false,\"defaultValue\":0,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"INTEGER\"},\"strategyNodeList\":[]},{\"nodeKey\":\"thirdChannelId\",\"strategy\":{\"allowNull\":false,\"defaultValue\":\"\",\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"pattern\":\"\",\"spElExpressionList\":[],\"valueType\":\"STRING\"},\"strategyNodeList\":[]},{\"nodeKey\":\"assetId\",\"strategy\":{\"allowNull\":false,\"defaultValue\":\"\",\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"pattern\":\"\",\"spElExpressionList\":[],\"valueType\":\"STRING\"},\"strategyNodeList\":[]},{\"nodeKey\":\"cusOrderId\",\"strategy\":{\"allowNull\":false,\"defaultValue\":\"\",\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"pattern\":\"\",\"spElExpressionList\":[],\"valueType\":\"STRING\"},\"strategyNodeList\":[]},{\"nodeKey\":\"capitalOrderId\",\"strategy\":{\"allowNull\":false,\"defaultValue\":\"\",\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"pattern\":\"\",\"spElExpressionList\":[],\"valueType\":\"STRING\"},\"strategyNodeList\":[]},{\"nodeKey\":\"orderType\",\"strategy\":{\"allowNull\":false,\"description\":\"\",\"enumStrategyList\":[],\"open\":true,\"spElExpressionList\":[],\"valueType\":\"ENUM\"},\"strategyNodeList\":[]},{\"nodeKey\":\"subOrderType\",\"strategy\":{\"allowNull\":false,\"description\":\"\",\"enumStrategyList\":[],\"open\":true,\"spElExpressionList\":[],\"valueType\":\"ENUM\"},\"strategyNodeList\":[]},{\"nodeKey\":\"loanTerm\",\"strategy\":{\"allowNull\":false,\"defaultValue\":0,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"INTEGER\"},\"strategyNodeList\":[]},{\"nodeKey\":\"loanAmount\",\"strategy\":{\"allowNull\":false,\"defaultValue\":0,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"LONG\"},\"strategyNodeList\":[]},{\"nodeKey\":\"paymentTime\",\"strategy\":{\"allowNull\":false,\"defaultValue\":-28800000,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":1861891200000,\"minLength\":-28800000,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"DATE\"},\"strategyNodeList\":[]},{\"nodeKey\":\"capitalPlanId\",\"strategy\":{\"allowNull\":false,\"defaultValue\":\"\",\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"pattern\":\"\",\"spElExpressionList\":[],\"valueType\":\"STRING\"},\"strategyNodeList\":[]},{\"nodeKey\":\"loanName\",\"strategy\":{\"allowNull\":false,\"defaultValue\":\"\",\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"pattern\":\"\",\"spElExpressionList\":[],\"valueType\":\"STRING\"},\"strategyNodeList\":[]},{\"nodeKey\":\"cusRate\",\"strategy\":{\"allowNull\":false,\"defaultValue\":0,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"INTEGER\"},\"strategyNodeList\":[]},{\"nodeKey\":\"annualRate\",\"strategy\":{\"allowNull\":false,\"defaultValue\":0,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"INTEGER\"},\"strategyNodeList\":[]},{\"nodeKey\":\"capitalRate\",\"strategy\":{\"allowNull\":false,\"defaultValue\":0,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"INTEGER\"},\"strategyNodeList\":[]},{\"nodeKey\":\"firstRepayDate\",\"strategy\":{\"allowNull\":false,\"defaultValue\":-28800000,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":1861891200000,\"minLength\":-28800000,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"DATE\"},\"strategyNodeList\":[]},{\"nodeKey\":\"fixedRepayDay\",\"strategy\":{\"allowNull\":false,\"defaultValue\":0,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"INTEGER\"},\"strategyNodeList\":[]},{\"nodeKey\":\"fixedBillDay\",\"strategy\":{\"allowNull\":false,\"defaultValue\":0,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"INTEGER\"},\"strategyNodeList\":[]},{\"nodeKey\":\"orderTime\",\"strategy\":{\"allowNull\":false,\"defaultValue\":-28800000,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":1861891200000,\"minLength\":-28800000,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"DATE\"},\"strategyNodeList\":[]},{\"nodeKey\":\"applyPayDate\",\"strategy\":{\"allowNull\":false,\"defaultValue\":-28800000,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":1861891200000,\"minLength\":-28800000,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"DATE\"},\"strategyNodeList\":[]},{\"nodeKey\":\"loanDays\",\"strategy\":{\"allowNull\":false,\"defaultValue\":0,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"INTEGER\"},\"strategyNodeList\":[]},{\"nodeKey\":\"insureModeNo\",\"strategy\":{\"allowNull\":false,\"defaultValue\":\"\",\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"pattern\":\"\",\"spElExpressionList\":[],\"valueType\":\"STRING\"},\"strategyNodeList\":[]}]},{\"nodeKey\":\"cusExpectRepays\",\"strategy\":{\"allowNull\":false,\"defaultValue\":[],\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"ARRAY\"},\"strategyNodeList\":[{\"nodeKey\":\"cusExpectRepays\",\"strategy\":{\"allowNull\":false,\"description\":\"\",\"enumStrategyList\":[],\"open\":true,\"spElExpressionList\":[],\"valueType\":\"DOMAIN\"},\"strategyNodeList\":[{\"nodeKey\":\"loanChannelId\",\"strategy\":{\"allowNull\":false,\"defaultValue\":0,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"INTEGER\"},\"strategyNodeList\":[]},{\"nodeKey\":\"thirdChannelId\",\"strategy\":{\"allowNull\":false,\"defaultValue\":\"\",\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"pattern\":\"\",\"spElExpressionList\":[],\"valueType\":\"STRING\"},\"strategyNodeList\":[]},{\"nodeKey\":\"assetId\",\"strategy\":{\"allowNull\":false,\"defaultValue\":\"\",\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"pattern\":\"\",\"spElExpressionList\":[],\"valueType\":\"STRING\"},\"strategyNodeList\":[]},{\"nodeKey\":\"cusOrderId\",\"strategy\":{\"allowNull\":false,\"defaultValue\":\"\",\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"pattern\":\"\",\"spElExpressionList\":[],\"valueType\":\"STRING\"},\"strategyNodeList\":[]},{\"nodeKey\":\"capitalOrderId\",\"strategy\":{\"allowNull\":false,\"defaultValue\":\"\",\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"pattern\":\"\",\"spElExpressionList\":[],\"valueType\":\"STRING\"},\"strategyNodeList\":[]},{\"nodeKey\":\"loanTerm\",\"strategy\":{\"allowNull\":false,\"defaultValue\":0,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"INTEGER\"},\"strategyNodeList\":[]},{\"nodeKey\":\"loanAmount\",\"strategy\":{\"allowNull\":false,\"defaultValue\":0,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"LONG\"},\"strategyNodeList\":[]},{\"nodeKey\":\"paymentDate\",\"strategy\":{\"allowNull\":false,\"defaultValue\":-28800000,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":1861891200000,\"minLength\":-28800000,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"DATE\"},\"strategyNodeList\":[]},{\"nodeKey\":\"repayTerm\",\"strategy\":{\"allowNull\":false,\"defaultValue\":0,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"INTEGER\"},\"strategyNodeList\":[]},{\"nodeKey\":\"repayDate\",\"strategy\":{\"allowNull\":false,\"defaultValue\":-28800000,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":1861891200000,\"minLength\":-28800000,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"DATE\"},\"strategyNodeList\":[]},{\"nodeKey\":\"repayTotal\",\"strategy\":{\"allowNull\":false,\"defaultValue\":0,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"LONG\"},\"strategyNodeList\":[]},{\"nodeKey\":\"repayPrincipal\",\"strategy\":{\"allowNull\":false,\"defaultValue\":0,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"LONG\"},\"strategyNodeList\":[]},{\"nodeKey\":\"repayFee\",\"strategy\":{\"allowNull\":false,\"defaultValue\":0,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"LONG\"},\"strategyNodeList\":[]},{\"nodeKey\":\"notRepayPrincipal\",\"strategy\":{\"allowNull\":false,\"defaultValue\":0,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"LONG\"},\"strategyNodeList\":[]}]}]},{\"nodeKey\":\"regressFlag\",\"strategy\":{\"allowNull\":false,\"defaultValue\":0,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"INTEGER\"},\"strategyNodeList\":[]}]},{\"nodeKey\":\"java.lang.Integer\",\"strategy\":{\"allowNull\":false,\"defaultValue\":0,\"description\":\"\",\"enumStrategyList\":[],\"maxLength\":0,\"minLength\":0,\"open\":true,\"spElExpressionList\":[],\"valueType\":\"INTEGER\"},\"strategyNodeList\":[]}]}";

    @Test
    public void testValid() {







    }
}
