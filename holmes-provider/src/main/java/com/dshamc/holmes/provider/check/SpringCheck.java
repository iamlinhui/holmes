package com.dshamc.holmes.provider.check;

import com.dshamc.cia.clearing.domain.CusExpectRepay;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
public class SpringCheck {


    public static boolean check(List<CusExpectRepay> cusExpectRepayList) {


        log.info("这里是cusExpectRepayList的自定义校验");

        return true;

    }
}
