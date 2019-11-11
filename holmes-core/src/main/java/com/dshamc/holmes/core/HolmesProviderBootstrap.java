package com.dshamc.holmes.core;

import com.ctrip.framework.apollo.spring.annotation.EnableApolloConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

import java.util.concurrent.CountDownLatch;


/**
 * @author lynn
 * @date 2019/11/4 16:52
 * @since v1.0.0
 */
@EnableAspectJAutoProxy
@EnableApolloConfig(value = "holmes")
@SpringBootApplication
public class HolmesProviderBootstrap {

    private static Logger logger = LoggerFactory.getLogger(HolmesProviderBootstrap.class);

    public static void main(String[] args) throws InterruptedException {
        SpringApplication.run(HolmesProviderBootstrap.class, args);
        logger.info("HolmesProviderBootstrap start success !!!");
        new CountDownLatch(1).await();
    }

}