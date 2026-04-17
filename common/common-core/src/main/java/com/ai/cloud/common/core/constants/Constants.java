package com.ai.cloud.common.core.constants;

/** 系统常量类. */
public final class Constants {

    /** 构造函数私有化，防止实例化. */
    private Constants() {
        // 工具类构造函数
    }

    /** JWT在请求头中的key. */
    public static final String JWT_HEADER = "Authorization";

    /** JWT前缀. */
    public static final String JWT_PREFIX = "Bearer ";

    /** JWT黑名单缓存前缀. */
    public static final String JWT_BLACKLIST_PREFIX = "jwt:blacklist:";

    /** 用户ID在token claim中的key. */
    public static final String USER_ID_CLAIM = "userId";

    /** 用户名在token claim中的key. */
    public static final String USERNAME_CLAIM = "username";

    /** RBAC服务名称. */
    public static final String RBAC_SERVICE_NAME = "rbac-service";

    /** 当前用户信息在请求属性中的key. */
    public static final String CURRENT_USER = "current_user";

    /** 系统管理员角色标识. */
    public static final String ADMIN_ROLE_CODE = "admin";

    /** 超级管理员角色标识. */
    public static final String SUPER_ADMIN_ROLE_CODE = "super_admin";

    /** 状态-启用. */
    public static final Integer STATUS_ENABLED = 1;

    /** 状态-禁用. */
    public static final Integer STATUS_DISABLED = 0;

    /** 删除状态-未删除. */
    public static final Integer NOT_DELETED = 0;

    /** 删除状态-已删除. */
    public static final Integer DELETED = 1;

    /** 菜单类型-目录. */
    public static final Integer MENU_TYPE_DIR = 0;

    /** 菜单类型-菜单. */
    public static final Integer MENU_TYPE_MENU = 1;

    /** 菜单类型-按钮. */
    public static final Integer MENU_TYPE_BUTTON = 2;

    /** 默认错误代码. */
    public static final Integer DEFAULT_ERROR_CODE = 500;

    /** 内存使用率高阈值. */
    public static final double HIGH_MEMORY_USAGE_THRESHOLD = 0.9;

    /** 内存使用率警告阈值. */
    public static final double WARN_MEMORY_USAGE_THRESHOLD = 0.8;

    /** MB单位转换因子. */
    public static final int MB_FACTOR = 1024 * 1024;

    /** 默认页面大小. */
    public static final long DEFAULT_PAGE_SIZE = 10L;

    /** 默认当前页. */
    public static final long DEFAULT_CURRENT_PAGE = 1L;

    /** 成功状态码. */
    public static final int SUCCESS_CODE = 200;

    /** 重定向状态码. */
    public static final int REDIRECT_CODE = 300;

    /** 错误请求状态码. */
    public static final int BAD_REQUEST_CODE = 400;

    /** 未授权状态码. */
    public static final int UNAUTHORIZED_CODE = 401;

    /** 禁止访问状态码. */
    public static final int FORBIDDEN_CODE = 403;

    /** 未找到状态码. */
    public static final int NOT_FOUND_CODE = 404;

    /** 服务器错误状态码. */
    public static final int ERROR_CODE = 500;

    /** 追踪ID长度 */
    public static final int TRACE_ID_LENGTH = 16;

    /** 角色前缀 (Spring Security). */
    public static final String ROLE_PREFIX = "ROLE_";

    /** 根节点 ID (通常用于树形结构). */
    public static final Long ROOT_PARENT_ID = 0L;

    /** 微信 API 成功响应码. */
    public static final int WECHAT_API_SUCCESS_CODE = 0;
}
