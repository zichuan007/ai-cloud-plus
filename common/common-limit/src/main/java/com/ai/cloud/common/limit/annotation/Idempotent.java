package com.ai.cloud.common.limit.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.concurrent.TimeUnit;

/**
 * 接口幂等性注解 防止重复提交，基于 Redis 实现
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-10
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Idempotent {

    /** 幂等 Key (支持 SpEL 表达式) */
    String key() default "";

    /** 幂等有效期 (默认 5 秒) */
    long expire() default 5;

    /** 时间单位 */
    TimeUnit timeUnit() default TimeUnit.SECONDS;

    /** 提示消息 */
    String message() default "请勿重复提交";
}
