package com.ai.cloud.common.core.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** 标记接口需要返回前端兼容的分页格式 当使用此注解时，分页结果将以 { data: [], total: 0, size: 10, current: 1, pages: 1 } 格式返回 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface FrontendPageCompatible {
    /** 是否启用前端兼容模式，默认为true */
    boolean value() default true;
}
