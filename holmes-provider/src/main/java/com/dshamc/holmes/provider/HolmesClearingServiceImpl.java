package com.dshamc.holmes.provider;

import com.dshamc.cia.clearing.domain.CapitalExpectRepay;
import com.dshamc.cia.clearing.domain.CapitalRealRepay;
import com.dshamc.cia.clearing.domain.ExpectCalcDetail;
import com.dshamc.cia.clearing.domain.RealCalcDetail;
import com.dshamc.holmes.Holmes;
import com.dshamc.holmes.HolmesClearingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.List;

/**
 * @author lynn
 * @date 2019/11/4 16:58
 * @since v1.0.0
 */
@Service
public class HolmesClearingServiceImpl implements HolmesClearingService {

    private static final Logger logger = LoggerFactory.getLogger(HolmesClearingServiceImpl.class);

    @Holmes(strategyKey = "inExpectCalc", channelExpression = "#expectCalcDetail?.order?.loanChannelId")
    @Override
    public List<CapitalExpectRepay> inExpectCalc(ExpectCalcDetail expectCalcDetail, Integer type) {
        return null;
    }

    @Holmes(strategyKey = "outExpectCalc",channelExpression = "#expectCalcDetail?.order?.loanChannelId")
    @Override
    public Object outExpectCalc(List<CapitalExpectRepay> capitalExpectRepayList) {
        return null;
    }

    @Override
    public Object inRealCalc(RealCalcDetail realCalcDetail) {
        return null;
    }

    @Override
    public Object outRealCalc(List<CapitalRealRepay> capitalRealRepayList) {
        return null;
    }


    public static void main2(String[] args) throws ClassNotFoundException {

        Field[] declaredFields = ExpectCalcDetail.class.getDeclaredFields();

        Class<?> aClass = ExpectCalcDetail.class.getClassLoader().loadClass("com.dshamc.cia.clearing.domain.PayOrder");


        for (Field declaredField : declaredFields) {

            Class<?> type = declaredField.getType();

//            System.out.println(type.equals(aClass));
//            System.out.println(type.equals(int.class));
//            System.out.println(type.equals(List.class));


            if (type.equals(aClass)) {

                Field[] declaredFieldsPayOrder = aClass.getDeclaredFields();

                for (Field field : declaredFieldsPayOrder) {
                    Class<?> type2 = field.getType();

                    String name = field.getName();
                    System.out.println(name);
                    System.out.println(type2.getTypeName());

                    //静态成员变量
                    Modifier.isStatic(field.getModifiers());
                }

            }

//            String name = declaredField.getName();
//            System.out.println(name);
//
//            System.out.println(type.getTypeName());
        }


    }
}
