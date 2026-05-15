package com.ai.cloud.rbac.common;

/**
 * 安全相关常量类 集中管理默认密码、登录失败次数、密码历史等安全配置常量
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-18
 */
public final class SecurityConstants {

    private SecurityConstants() {
        // 工具类构造函数
    }

    // ==================== 默认密码 ====================

    /** 用户初始默认密码 */
    public static final String DEFAULT_PASSWORD = "Aa123456!";

    // ==================== 角色标识 ====================

    /** 管理员角色编码 */
    public static final String ADMIN_ROLE_CODE = "ADMIN";

    // ==================== 登录安全 ====================

    /** 最大登录失败次数，超过后锁定账号 */
    public static final int MAX_LOGIN_ATTEMPTS = 5;

    // ==================== 密码历史 ====================

    /** 密码历史记录数量，用于检查新密码是否与历史密码重复 */
    public static final int PASSWORD_HISTORY_COUNT = 3;
}
