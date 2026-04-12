package com.ai.cloud.common.security.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * API 接口签名验证注解
 * 标注此注解的接口将进行签名校验，防止请求被篡改或重放
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-12
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface ApiSignature {

    /**
     * 签名有效期（秒），默认 300 秒（5 分钟）
     */
    long expire() default 300;

    /**
     * 是否需要验证请求体签名
     */
    boolean checkBody() default true;
}
