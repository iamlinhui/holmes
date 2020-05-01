package cn.promptness.holmes.core.config;


import org.springframework.context.annotation.Import;

import java.lang.annotation.*;

/**
 * @author lynn
 * @date 2020/4/17 18:44
 * @since v1.0.0
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Documented
@Import(HolmesImportRegistrar.class)
public @interface EnableHolmes {

    /**
     * domain 的路径
     */
    String[] basePackages() default {};

    /**
     * 本地配置文件路径
     */
    String[] resources() default {"classpath:/holmes.properties"};
}
