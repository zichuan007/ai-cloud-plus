package com.ai.cloud.workflow.api.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 幂等性注解 用于防止接口重复提交
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-11
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Idempotent {

    /** 幂等 Key 的前缀 */
    String prefix() default "workflow:idempotent:";

    /** 锁过期时间 (秒) */
    long expire() default 5;
}
