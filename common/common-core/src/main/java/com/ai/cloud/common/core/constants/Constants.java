package com.ai.cloud.common.core.constants;

/**
 * 系统常量类.
 */
public final class Constants {

    /**
     * 构造函数私有化，防止实例化.
     */
    private Constants() {
        // 工具类构造函数
    }

    /**
     * JWT在请求头中的key
     */
    public static final String JWT_HEADER = "Authorization";

    /**
     * JWT前缀
     */
    public static final String JWT_PREFIX = "Bearer ";

    /**
     * JWT黑名单缓存前缀
     */
    public static final String JWT_BLACKLIST_PREFIX = "jwt:blacklist:";

    /**
     * 用户ID在token claim中的key
     */
    public static final String USER_ID_CLAIM = "userId";

    /**
     * 用户名在token claim中的key
     */
    public static final String USERNAME_CLAIM = "username";

    /**
     * RBAC服务名称
     */
    public static final String RBAC_SERVICE_NAME = "rbac-service";

    /**
     * 当前用户信息在请求属性中的key
     */
    public static final String CURRENT_USER = "current_user";

    /**
     * 系统管理员角色标识
     */
    public static final String ADMIN_ROLE_CODE = "admin";

    /**
     * 超级管理员角色标识
     */
    public static final String SUPER_ADMIN_ROLE_CODE = "super_admin";

    /**
     * 状态-启用
     */
    public static final Integer STATUS_ENABLED = 1;

    /**
     * 状态-禁用
     */
    public static final Integer STATUS_DISABLED = 0;

    /**
     * 删除状态-未删除
     */
    public static final Integer NOT_DELETED = 0;

    /**
     * 删除状态-已删除
     */
    public static final Integer DELETED = 1;

    /**
     * 菜单类型-目录
     */
    public static final Integer MENU_TYPE_DIR = 0;

    /**
     * 菜单类型-菜单
     */
    public static final Integer MENU_TYPE_MENU = 1;

    /**
     * 菜单类型-按钮
     */
    public static final Integer MENU_TYPE_BUTTON = 2;

}

