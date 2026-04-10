package com.ai.cloud.common.validation.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import javax.validation.Constraint;
import javax.validation.Payload;

import com.ai.cloud.common.validation.validator.EnumValueValidator;

/**
 * 枚举值校验注解
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-10
 */
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = EnumValueValidator.class)
@Documented
public @interface EnumValue {

    String message() default "枚举值不正确";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    /** 枚举类 */
    Class<? extends Enum<?>> enumClass();

    /** 枚举值字段名 (默认为 name) */
    String field() default "name";
}
