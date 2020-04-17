package cn.promptness.holmes.core.config;


import org.springframework.context.annotation.Import;

import java.lang.annotation.*;

/**
 *
 * @author lynn
 * @date 2020/4/17 18:44
 * @since v1.0.0
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Documented
@Import(HolmesImportRegistrar.class)
public @interface EnableHolmes {

    String[] basePackages() default {};
}
