package com.dshamc.holmes.provider.service;

import com.dshamc.cia.clearing.domain.CapitalExpectRepay;
import com.dshamc.cia.clearing.domain.CapitalRealRepay;
import com.dshamc.cia.clearing.domain.ExpectCalcDetail;
import com.dshamc.cia.clearing.domain.RealCalcDetail;
import com.dshamc.holmes.HolmesClearingService;
import com.dshamc.holmes.provider.pojo.Holmes;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class HolmesClearingServiceImpl implements HolmesClearingService {

    @Override
    @Holmes(strategyKey = "inExpectCalc", channelExpression = "#expectCalcDetail?.order?.loanChannelId",describe = "expectCalc入参校验")
    public void inExpectCalc(ExpectCalcDetail expectCalcDetail, Integer type) {

    }

    @Override
    @Holmes(strategyKey = "outExpectCalc", channelExpression = "#capitalExpectRepayList[0].loanChannelId")
    public void outExpectCalc(List<CapitalExpectRepay> capitalExpectRepayList) {

    }

    @Override
    public void inRealCalc(RealCalcDetail realCalcDetail) {

    }

    @Override
    public void outRealCalc(List<CapitalRealRepay> capitalRealRepayList) {

    }
}
