package com.ai.cloud.common.log.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 操作日志注解 记录用户操作行为，用于审计
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-10
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface OperationLog {

    /** 操作模块 */
    String module() default "";

    /** 操作类型 */
    OperationType type() default OperationType.OTHER;

    /** 操作描述 */
    String description() default "";

    /** 是否记录请求参数 */
    boolean recordParams() default true;

    /** 是否记录响应结果 */
    boolean recordResult() default false;

    /** 是否记录异常信息 */
    boolean recordException() default true;

    public enum OperationType {
        CREATE("新增"),
        UPDATE("修改"),
        DELETE("删除"),
        QUERY("查询"),
        EXPORT("导出"),
        IMPORT("导入"),
        LOGIN("登录"),
        LOGOUT("登出"),
        OTHER("其他");

        private final String description;

        OperationType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }
}
