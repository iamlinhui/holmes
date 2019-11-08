package com.dshamc.holmes.provider.service;

import com.dshamc.cia.clearing.domain.CapitalExpectRepay;
import com.dshamc.cia.clearing.domain.CapitalRealRepay;
import com.dshamc.cia.clearing.domain.ExpectCalcDetail;
import com.dshamc.cia.clearing.domain.RealCalcDetail;
import com.dshamc.holmes.HolmesClearingService;
import com.dshamc.holmes.ValidateResult;
import com.dshamc.holmes.provider.pojo.Holmes;
import org.apache.dubbo.config.annotation.Service;

import java.util.List;

@Service(version = "1.0.0")
public class HolmesClearingServiceImpl implements HolmesClearingService {

    @Override
    @Holmes(strategyKey = "inExpectCalc", channelExpression = "#expectCalcDetail?.order?.loanChannelId", describe = "expectCalc入参校验")
    public ValidateResult inExpectCalc(ExpectCalcDetail expectCalcDetail, Integer type) {
        return null;
    }

    @Override
    @Holmes(strategyKey = "outExpectCalc", channelExpression = "#capitalExpectRepayList[0].loanChannelId", describe = "expectCalc出参校验")
    public ValidateResult outExpectCalc(List<CapitalExpectRepay> capitalExpectRepayList) {
        return null;
    }

    @Holmes(strategyKey = "inRealCalc", channelExpression = "#realCalcDetail?.cusRealRepays[0].loanChannelId", describe = "inRealCalc入参校验")
    @Override
    public ValidateResult inRealCalc(RealCalcDetail realCalcDetail) {
        return null;
    }

    @Holmes(strategyKey = "outRealCalc", channelExpression = "#capitalRealRepayList[0].loanChannelId", describe = "inRealCalc出参校验")
    @Override
    public ValidateResult outRealCalc(List<CapitalRealRepay> capitalRealRepayList) {
        return null;
    }
}
