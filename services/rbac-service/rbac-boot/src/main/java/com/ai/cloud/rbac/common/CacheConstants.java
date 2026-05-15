package com.ai.cloud.rbac.common;

/**
 * 缓存键常量类 集中管理所有 Redis 缓存键前缀，避免硬编码导致的维护困难和键冲突
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-12
 */
public final class CacheConstants {

    private CacheConstants() {}

    // ==================== 用户相关 ====================

    /** 用户信息缓存: user:info:{userId} */
    public static final String USER_INFO_KEY = "user:info:";

    /** 用户菜单缓存: user:menus:{userId} */
    public static final String USER_MENUS_KEY = "user:menus:";

    /** 用户布隆过滤器: user:bloom:filter */
    public static final String USER_BLOOM_FILTER = "user:bloom:filter";

    // ==================== 认证相关 ====================

    /** 登录失败锁定: login:lock:{username} */
    public static final String LOGIN_LOCK_KEY = "login:lock:";

    /** 登录失败计数: login:fail:{username} */
    public static final String LOGIN_FAIL_KEY = "login:fail:";

    /** 刷新令牌: token:refresh:{refreshToken} */
    public static final String REFRESH_TOKEN_KEY = "token:refresh:";

    /** 用户权限缓存: user:permissions:{userId} */
    public static final String USER_PERMISSIONS_KEY = "user:permissions:";

    // ==================== 验证码相关 ====================

    /** 验证码: code:{type}:{email} */
    public static final String VERIFICATION_CODE_KEY = "code:";
}
