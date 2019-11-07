package com.dshamc.holmes.provider.pojo;

import javax.validation.Constraint;
import javax.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.*;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

/**
 * 福尔摩斯 参数校验
 *
 * @author lynn
 * @date 2019/11/4 14:32
 * @since v1.0.0
 */
@Target({METHOD, FIELD, ANNOTATION_TYPE, CONSTRUCTOR, PARAMETER})
@Retention(RUNTIME)
@Documented
@Constraint(validatedBy = {})
public @interface Holmes {

    boolean required() default true;

    /**
     * 入参和出参规则
     *
     * @return 规则
     */
    String strategyKey();

    String channelExpression();

    String describe() default "";


}
