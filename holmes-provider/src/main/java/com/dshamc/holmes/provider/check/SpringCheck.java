package com.dshamc.holmes.provider.check;

import com.dshamc.cia.clearing.domain.CusExpectRepay;
import com.dshamc.cia.clearing.domain.ExpectCalcDetail;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * 自定义校验
 *
 * @author lynn
 * @date 2019/11/7 12:15
 * @since v1.0.0
 */
@Slf4j
public class SpringCheck {


    public static boolean check(ExpectCalcDetail expectCalcDetail , Integer type) {


        log.info("这里是cusExpectRepayList的自定义校验{},{}",expectCalcDetail,type);

        return true;

    }
}
