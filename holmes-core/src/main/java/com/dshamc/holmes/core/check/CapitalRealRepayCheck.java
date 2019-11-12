package com.dshamc.holmes.core.check;

import com.dshamc.cia.clearing.domain.CapitalRealRepay;
import com.dshamc.cia.clearing.domain.RealCalcDetail;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * 计算实还  自定义出参校验
 *
 * @author lynn
 * @date 2019/11/12 16:23
 * @since v1.0.0
 */
@Slf4j
public class CapitalRealRepayCheck {

    /**
     * 注意:返回值统一形参列表名为result
     *
     * @author lynn
     * @date 2019/11/12 16:23
     * @since v1.0.0
     */
    public static boolean check(RealCalcDetail realCalcDetail, List<CapitalRealRepay> result) {
        log.debug("这里是CapitalRealRepayCheck的自定义校验");

        return true;
    }
}
