package com.dshamc.holmes.core.check;

import com.dshamc.cia.clearing.domain.CapitalExpectRepay;
import com.dshamc.cia.clearing.domain.ExpectCalcDetail;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * 计算预计还款  自定义出参校验
 *
 * @author lynn
 * @date 2019/11/12 16:24
 * @since v1.0.0
 */
@Slf4j
public class CapitalExpectRepayCheck {

    /**
     * 注意:返回值统一形参列表名为result
     *
     * @param
     * @return
     * @author lynn
     * @date 2019/11/12 16:31
     * @since v1.0.0
     */
    public static boolean check(ExpectCalcDetail expectCalcDetail, List<CapitalExpectRepay> result) {

        log.debug("这里是CapitalExpectRepayCheck的自定义校验");

        return true;
    }
}
