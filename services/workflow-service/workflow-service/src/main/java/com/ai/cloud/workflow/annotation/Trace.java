package com.ai.cloud.workflow.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * APM 追踪注解 用于标记核心业务方法，便于 SkyWalking 等 APM 工具追踪调用链。
 * 当项目引入 SkyWalking Agent 时，该注解会被自动识别并生成追踪 Span。
 * 当前作为占位注解使用，后续可替换为 org.apache.skywalking.apm.toolkit.trace.Trace。
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-18
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Trace {

    /**
     * 追踪操作名称，默认为方法名
     *
     * @return 操作名称
     */
    String operationName() default "";
}
