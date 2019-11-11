package com.dshamc.holmes.core;

import com.ctrip.framework.apollo.spring.annotation.EnableApolloConfig;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.EnableAspectJAutoProxy;


/**
 * @author lynn
 * @date 2019/11/4 16:52
 * @since v1.0.0
 */
@ComponentScan(basePackages = "{cn.dshamc.holmes.core}")
@EnableAspectJAutoProxy
@EnableApolloConfig(value = "holmes")
public class HolmesProviderBootstrap {

}