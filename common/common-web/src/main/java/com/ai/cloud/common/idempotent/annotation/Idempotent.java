package com.ai.cloud.common.idempotent.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 幂等性注解 标注在 Controller 方法上，防止接口重复提交
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-12
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Idempotent {

    /**
     * 幂等键前缀
     */
    String prefix() default "idempotent:";

    /**
     * 幂等键过期时间（秒）
     */
    int expire() default 5;

    /**
     * 幂等键生成策略
     */
    KeyStrategy strategy() default KeyStrategy.TOKEN;

    /**
     * 错误提示信息
     */
    String message() default "请勿重复提交";

    /**
     * 幂等键生成策略枚举
     */
    enum KeyStrategy {
        /** 基于 Token 校验（前端先获取 Token，提交时携带） */
        TOKEN,
        /** 基于请求参数 MD5 校验 */
        PARAM_MD5,
        /** 基于用户 ID + 接口路径校验 */
        USER_PATH
    }
}
