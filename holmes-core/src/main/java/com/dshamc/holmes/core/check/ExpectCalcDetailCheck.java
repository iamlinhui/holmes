package com.dshamc.holmes.core.check;

import com.dshamc.cia.clearing.domain.ExpectCalcDetail;
import lombok.extern.slf4j.Slf4j;

/**
 * 自定义校验
 *
 * @author lynn
 * @date 2019/11/7 12:15
 * @since v1.0.0
 */
@Slf4j
public class ExpectCalcDetailCheck {


    public static boolean check(ExpectCalcDetail expectCalcDetail) {


        log.info("这里是expectCalcDetail的自定义校验{}",expectCalcDetail);

        return true;

    }
}
