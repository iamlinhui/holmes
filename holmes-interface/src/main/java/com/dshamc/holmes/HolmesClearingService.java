package com.dshamc.holmes;

import com.dshamc.cia.clearing.domain.CapitalExpectRepay;
import com.dshamc.cia.clearing.domain.CapitalRealRepay;
import com.dshamc.cia.clearing.domain.ExpectCalcDetail;
import com.dshamc.cia.clearing.domain.RealCalcDetail;

import java.util.List;

public interface HolmesClearingService {


    ValidateResult inExpectCalc(ExpectCalcDetail expectCalcDetail, Integer type);

    ValidateResult outExpectCalc(List<CapitalExpectRepay> capitalExpectRepayList);

    ValidateResult inRealCalc(RealCalcDetail realCalcDetail);

    ValidateResult outRealCalc(List<CapitalRealRepay> capitalRealRepayList);
}
