package com.dshamc.test;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.util.IOUtils;
import com.dshamc.cia.clearing.domain.CusExpectRepay;
import com.dshamc.cia.clearing.domain.ExpectCalcDetail;
import com.dshamc.cia.clearing.domain.PayOrder;
import com.dshamc.cia.commons.utils.file.FileUtils;
import com.dshamc.cia.platform.enums.ActualOrderType;
import com.dshamc.cia.platform.enums.OrderType;
import com.dshamc.holmes.HolmesClearingService;
import com.dshamc.holmes.ValidateResult;
import com.dshamc.holmes.provider.DubboProviderBootstrap;
import com.dshamc.holmes.provider.executor.ValidHandler;
import com.dshamc.holmes.provider.pojo.Holmes;
import com.dshamc.holmes.provider.pojo.Strategy;
import com.dshamc.holmes.provider.pojo.StrategyNode;
import com.dshamc.holmes.provider.pojo.ValueType;
import com.dshamc.holmes.provider.service.HolmesClearingServiceImpl;
import com.google.common.collect.Lists;
import org.apache.curator.shaded.com.google.common.collect.ImmutableList;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.core.io.ClassPathResource;
import org.springframework.test.context.junit4.SpringRunner;

import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.InputStream;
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

            boolean isPublic = Modifier.isPublic(declaredMethod.getModifiers());
            Holmes holmes = AnnotationUtils.findAnnotation(declaredMethod, Holmes.class);

            if (isPublic && holmes != null) {

                Strategy strategy = new Strategy();
                strategy.setOpen(Boolean.TRUE);
                strategy.setValueType(ValueType.ROOT);

                StrategyNode strategyRootNode = new StrategyNode();
                strategyRootNode.setNodeKey(holmes.strategyKey());
                strategyRootNode.setStrategy(strategy);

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
    private HolmesClearingService holmesClearingService;


    @Test
    public void testValid() {

        PayOrder payOrder = new PayOrder();
        payOrder.setCapitalRate(0);
        payOrder.setLoanChannelId(1150);
        payOrder.setAssetId("");
        payOrder.setCusOrderId("");
        payOrder.setCapitalOrderId("");
        payOrder.setOrderType(OrderType.CASH);
        payOrder.setSubOrderType(ActualOrderType.BILL_DELAY);
        payOrder.setCapitalPlanId("");
        payOrder.setLoanName("");
        payOrder.setLoanTerm(1);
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
        cusExpectRepay.setLoanTerm(1);
        cusExpectRepay.setLoanAmount(0L);
        cusExpectRepay.setPaymentDate(new Date());
        cusExpectRepay.setRepayTerm(1);
        cusExpectRepay.setRepayDate(new Date());
        cusExpectRepay.setRepayTotal(0L);
        cusExpectRepay.setRepayPrincipal(0L);
        cusExpectRepay.setRepayFee(0L);
        cusExpectRepay.setNotRepayPrincipal(0L);
        cusExpectRepay.setLoanChannelId(1150);
        cusExpectRepay.setThirdChannelId("");




        List<CusExpectRepay> cusExpectRepays = Lists.newArrayList();
        cusExpectRepays.add(cusExpectRepay);



        ExpectCalcDetail expectCalcDetail = new ExpectCalcDetail();
        expectCalcDetail.setOrder(payOrder);
        expectCalcDetail.setCusExpectRepays(cusExpectRepays);
        expectCalcDetail.setRegressFlag(0);




        Integer type = 0;


        for (int i = 0; i < 10; i++) {
            long l = System.currentTimeMillis();

            ValidateResult validateResult = holmesClearingService.inExpectCalc(expectCalcDetail, type);

            System.out.println(validateResult);


            System.out.println(System.currentTimeMillis() - l);
        }



    }

    @Test
    public void testJson() throws IOException {

        ClassPathResource resource = new ClassPathResource("ExpectCalc.json");

        InputStream inputStream = resource.getInputStream();

        StringBuilder stringBuilder = new StringBuilder();

        byte[] bs = new byte[1024];
        int len;
        while ((len = inputStream.read(bs)) != -1) {
            stringBuilder.append(new String(bs, 0, len));
        }
        inputStream.close();


        ExpectCalcDetail detail = JSON.parseObject(stringBuilder.toString(), ExpectCalcDetail.class);
        Integer type = 0;

        for (int i = 0; i < 10; i++) {
            long l = System.currentTimeMillis();

            ValidateResult validateResult = holmesClearingService.inExpectCalc(detail, type);
            System.out.println(validateResult);


            System.out.println(System.currentTimeMillis() - l);
        }

    }
}
