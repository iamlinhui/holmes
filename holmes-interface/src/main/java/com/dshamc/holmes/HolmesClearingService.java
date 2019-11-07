package com.dshamc.holmes;

import com.dshamc.cia.clearing.domain.CapitalExpectRepay;
import com.dshamc.cia.clearing.domain.CapitalRealRepay;
import com.dshamc.cia.clearing.domain.ExpectCalcDetail;
import com.dshamc.cia.clearing.domain.RealCalcDetail;

import java.util.List;

public interface HolmesClearingService {


    void inExpectCalc(ExpectCalcDetail expectCalcDetail ,Integer type);

    void outExpectCalc(List<CapitalExpectRepay> capitalExpectRepayList);

    void inRealCalc(RealCalcDetail realCalcDetail);

    void outRealCalc(List<CapitalRealRepay> capitalRealRepayList);
}
