package com.dshamc.holmes.core.check;

import com.dshamc.cia.clearing.domain.RealCalcDetail;
import lombok.extern.slf4j.Slf4j;

/**
 * 计算实还  自定义入参校验
 *
 * @author lynn
 * @date 2019/11/11 22:29
 * @since v1.0.0
 */
@Slf4j
public class RealCalcDetailCheck {

    public static boolean check(RealCalcDetail realCalcDetail) {


        log.info("这里是realCalcDetail的自定义校验{}", realCalcDetail);

        return true;

    }
}
