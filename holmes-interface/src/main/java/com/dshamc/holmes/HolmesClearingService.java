package com.dshamc.holmes;

import com.dshamc.cia.clearing.domain.CapitalExpectRepay;
import com.dshamc.cia.clearing.domain.CapitalRealRepay;
import com.dshamc.cia.clearing.domain.ExpectCalcDetail;
import com.dshamc.cia.clearing.domain.RealCalcDetail;

import java.util.List;

public interface HolmesClearingService {


    List<CapitalExpectRepay> inExpectCalc(ExpectCalcDetail expectCalcDetail ,Integer type);

    Object outExpectCalc(List<CapitalExpectRepay> capitalExpectRepayList);

    Object inRealCalc(RealCalcDetail realCalcDetail);

    Object outRealCalc(List<CapitalRealRepay> capitalRealRepayList);
}
