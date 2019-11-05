package com.dshamc.holmes.provider;

import com.dshamc.holmes.provider.executor.ValidHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;


/**
 * @author lynn
 * @date 2019/11/4 16:52
 * @since v1.0.0
 */
@SpringBootApplication
public class DubboProviderBootstrap {


    private static final Logger logger = LoggerFactory.getLogger(DubboProviderBootstrap.class);

    public static void main(String[] args) {
        SpringApplication.run(DubboProviderBootstrap.class, args);
        logger.info("DubboProviderBootstrap start success ...");
    }
}