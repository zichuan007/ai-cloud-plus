package com.ai.cloud.common.security.util;

import com.ai.cloud.common.core.entity.UserInfo;

/** 用户上下文持有者 - 支持跨线程传递用户信息 */
public class UserContextHolder {

    private static final ThreadLocal<UserInfo> USER_INFO_HOLDER = new ThreadLocal<>();

    /** 设置用户信息到上下文中 */
    public static void setUserInfo(UserInfo userInfo) {
        USER_INFO_HOLDER.set(userInfo);
    }

    /** 获取当前用户信息 */
    public static UserInfo getUserInfo() {
        return USER_INFO_HOLDER.get();
    }

    /** 获取当前用户ID */
    public static Long getCurrentUserId() {
        UserInfo userInfo = getUserInfo();
        return userInfo != null ? userInfo.getId() : null;
    }

    /** 获取当前用户名 */
    public static String getCurrentUsername() {
        UserInfo userInfo = getUserInfo();
        return userInfo != null ? userInfo.getUsername() : null;
    }

    /** 清除用户上下文 */
    public static void clear() {
        USER_INFO_HOLDER.remove();
    }
}
