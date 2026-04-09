package com.ai.cloud.common.core.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** 性能追踪注解. 用于标记需要进行性能监控的方法 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface PerformanceTracked {

    /**
     * 描述信息.
     *
     * @return 描述信息
     */
    String value() default "";

    /**
     * 是否记录参数信息（默认不记录，出于安全考虑）.
     *
     * @return 是否记录参数
     */
    boolean logParameters() default false;

    /**
     * 是否记录返回值（默认不记录，出于安全考虑）.
     *
     * @return 是否记录返回值
     */
    boolean logReturnValue() default false;
}
