package com.ai.cloud.common.core.annotation;

import java.lang.annotation.*;

/**
 * 数据权限过滤注解 用于 Mapper 接口或方法上，自动拼接数据权限 SQL
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-17
 */
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface DataScope {
    /** 部门表的别名 (例如: d.dept_id) 默认为 "d" */
    String deptAlias() default "d";

    /** 用户表的别名 (例如: u.create_user_id) 默认为 "u" */
    String userAlias() default "u";

    /** 部门字段名 (默认为 dept_id) */
    String deptColumn() default "dept_id";

    /** 用户字段名 (默认为 create_user_id) */
    String userColumn() default "create_user_id";

    /** 权限字符 (用于区分不同业务的数据权限) 默认为空，表示使用全局默认配置 */
    String permission() default "";
}
