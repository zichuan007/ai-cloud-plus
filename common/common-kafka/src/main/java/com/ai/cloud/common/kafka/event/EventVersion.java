package com.ai.cloud.common.kafka.event;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 事件版本注解 用于标记事件的版本信息
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface EventVersion {
    String value() default "1.0";
}
