package cn.promptness.holmes.core.pojo;

import javax.validation.Constraint;
import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.METHOD;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

/**
 * 福尔摩斯 参数校验
 *
 * @author lynn
 * @date 2019/11/4 14:32
 * @since v1.0.0
 */
@Target({METHOD})
@Retention(RUNTIME)
@Documented
@Constraint(validatedBy = {})
public @interface Holmes {

    boolean required() default true;

    /**
     * 入参规则
     *
     * @return 规则
     */
    String inStrategyKey() default "''";


    /**
     * 入参默认规则
     *
     * @return 规则
     */
    String inDefaultStrategyKey() default "''";

    /**
     * 出参规则
     *
     * @return 规则
     */
    String outStrategyKey() default "''";


    /**
     * 出参规则
     *
     * @return 规则
     */
    String outDefaultStrategyKey() default "''";


    String describe() default "";


    /**
     * 校验标识 eg:#expectCalcDetail.order.loanChannelId + '-' + #expectCalcDetail.order.cusOrderId
     *
     * @return 校验标识
     */
    String uniqueKey() default "''";


}
