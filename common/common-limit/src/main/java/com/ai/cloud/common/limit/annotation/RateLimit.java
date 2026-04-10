package com.ai.cloud.common.limit.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.concurrent.TimeUnit;

/**
 * 限流注解 基于 Redis + Lua 脚本实现分布式限流
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-10
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RateLimit {

    /** 限流 Key 前缀 */
    String key() default "";

    /** 时间窗口内最大请求数 */
    int limit() default 100;

    /** 时间窗口大小 */
    long period() default 1;

    /** 时间单位 */
    TimeUnit timeUnit() default TimeUnit.SECONDS;

    /** 限流提示消息 */
    String message() default "请求过于频繁，请稍后再试";
}
