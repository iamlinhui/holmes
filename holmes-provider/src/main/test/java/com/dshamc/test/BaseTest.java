package com.dshamc.test;

import com.alibaba.fastjson.JSON;
import com.dshamc.cia.clearing.domain.CusExpectRepay;
import com.dshamc.cia.clearing.domain.ExpectCalcDetail;
import com.dshamc.cia.clearing.domain.PayOrder;
import com.dshamc.cia.platform.enums.ActualOrderType;
import com.dshamc.cia.platform.enums.OrderType;
import com.dshamc.holmes.Holmes;
import com.dshamc.holmes.StrategyNode;
import com.dshamc.holmes.provider.DubboProviderBootstrap;
import com.dshamc.holmes.provider.HolmesClearingServiceImpl;
import com.dshamc.holmes.provider.executor.ValidHandler;
import com.google.common.collect.Lists;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.test.context.junit4.SpringRunner;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Parameter;
import java.util.Date;
import java.util.List;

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


    @Autowired
    private HolmesClearingServiceImpl holmesClearingService;


    @Test
    public void testValid() {

        PayOrder payOrder = new PayOrder();
        payOrder.setCapitalRate(0);
        payOrder.setLoanChannelId(0);
        payOrder.setAssetId("");
        payOrder.setCusOrderId("");
        payOrder.setCapitalOrderId("");
        payOrder.setOrderType(OrderType.CASH);
        payOrder.setSubOrderType(ActualOrderType.BILL_DELAY);
        payOrder.setCapitalPlanId("");
        payOrder.setLoanName("");
        payOrder.setLoanTerm(0);
        payOrder.setLoanAmount(0L);
        payOrder.setPaymentTime(new Date());
        payOrder.setCusRate(0);
        payOrder.setThirdChannelId("");
        payOrder.setFirstRepayDate(new Date());
        payOrder.setFixedRepayDay(0);
        payOrder.setFixedBillDay(0);
        payOrder.setApplyPayDate(new Date());
        payOrder.setOrderTime(new Date());
        payOrder.setLoanDays(0);
        payOrder.setInsureModeNo("");
        payOrder.setAnnualRate(0);


        CusExpectRepay cusExpectRepay = new CusExpectRepay();
        cusExpectRepay.setAssetId("");
        cusExpectRepay.setCusOrderId("");
        cusExpectRepay.setCapitalOrderId("");
        cusExpectRepay.setLoanTerm(0);
        cusExpectRepay.setLoanAmount(0L);
        cusExpectRepay.setPaymentDate(new Date());
        cusExpectRepay.setRepayTerm(0);
        cusExpectRepay.setRepayDate(new Date());
        cusExpectRepay.setRepayTotal(0L);
        cusExpectRepay.setRepayPrincipal(0L);
        cusExpectRepay.setRepayFee(0L);
        cusExpectRepay.setNotRepayPrincipal(0L);
        cusExpectRepay.setLoanChannelId(10);
        cusExpectRepay.setThirdChannelId("");




        List<CusExpectRepay> cusExpectRepays = Lists.newArrayList();
        cusExpectRepays.add(cusExpectRepay);



        ExpectCalcDetail expectCalcDetail = new ExpectCalcDetail();
        expectCalcDetail.setOrder(payOrder);
        expectCalcDetail.setCusExpectRepays(cusExpectRepays);
        expectCalcDetail.setRegressFlag(0);




        Integer type = 0;


        long l = System.currentTimeMillis();

        holmesClearingService.inExpectCalc(expectCalcDetail, type);


        System.out.println(System.currentTimeMillis() - l);



    }
}
