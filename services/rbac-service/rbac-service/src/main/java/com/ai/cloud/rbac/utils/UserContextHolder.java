package com.ai.cloud.rbac.utils;

import java.util.concurrent.Callable;

import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;

import com.alibaba.ttl.TransmittableThreadLocal;
import com.alibaba.ttl.TtlCallable;
import com.alibaba.ttl.TtlRunnable;

import com.ai.cloud.common.core.constants.Constants;
import com.ai.cloud.rbac.dao.entity.UserInfo;

/** 用户上下文持有者 使用阿里巴巴TransmittableThreadLocal确保在线程池中也能正确传递用户信息 */
public class UserContextHolder {

    private static final TransmittableThreadLocal<UserInfo> USER_CONTEXT =
            new TransmittableThreadLocal<>();

    /**
     * 设置当前用户信息
     *
     * @param userInfo 用户信息
     */
    public static void setUserInfo(UserInfo userInfo) {

        USER_CONTEXT.set(userInfo);
    }

    /**
     * 设置当前用户信息（兼容旧方法名）
     *
     * @param userInfo 用户信息
     */
    public static void setUser(UserInfo userInfo) {
        // 直接设置用户信息
        setUserInfo(userInfo);
    }

    /**
     * 获取当前用户信息（兼容旧方法名 - example.rbac版本）
     *
     * @return 用户信息
     */
    public static UserInfo getCurrentUser() {

        return getUserInfo();
    }

    /**
     * 获取当前用户信息
     *
     * @return 用户信息
     */
    public static UserInfo getUserInfo() {
        // 优先从ThreadLocal获取（适用于异步场景）
        UserInfo userInfo = USER_CONTEXT.get();
        if (userInfo != null) {
            return userInfo;
        }

        // 检查 common-security 的 UserContextHolder
        com.ai.cloud.common.core.entity.UserInfo commonUserInfo =
                com.ai.cloud.common.security.util.UserContextHolder.getUserInfo();
        if (commonUserInfo != null) {
            // 转换为 rbac 的 UserInfo
            UserInfo rbacUserInfo = new UserInfo();
            rbacUserInfo.setId(commonUserInfo.getId());
            rbacUserInfo.setUsername(commonUserInfo.getUsername());
            return rbacUserInfo;
        }

        // 如果ThreadLocal为空，尝试从请求上下文获取（适用于同步请求）
        return getUserInfoFromRequest();
    }

    /**
     * 获取当前用户信息（兼容旧方法名 - example.rbac版本）
     *
     * @return 用户信息
     */
    public static UserInfo getLegacyCurrentUser() {

        UserInfo userInfo = USER_CONTEXT.get();
        if (userInfo != null) {
            // 返回当前格式（已经是正确格式）
            return userInfo;
        }

        // 如果ThreadLocal为空，尝试从请求上下文获取（适用于同步请求）
        RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
        if (requestAttributes != null) {
            String username =
                    (String)
                            requestAttributes.getAttribute(
                                    Constants.CURRENT_USER, RequestAttributes.SCOPE_REQUEST);
            Long userId =
                    (Long)
                            requestAttributes.getAttribute(
                                    Constants.USER_ID_CLAIM, RequestAttributes.SCOPE_REQUEST);

            if (username != null && userId != null) {
                UserInfo legacyFormat = new UserInfo();
                legacyFormat.setId(userId);
                legacyFormat.setUsername(username);
                return legacyFormat;
            }
        }
        return null;
    }

    /**
     * 获取当前用户ID
     *
     * @return 用户ID
     */
    public static Long getUserId() {

        UserInfo userInfo = USER_CONTEXT.get();
        if (userInfo != null) {
            return userInfo.getId();
        }

        // 尝试从 common-security 的 UserContextHolder 获取（JWT Filter 设置的）
        com.ai.cloud.common.core.entity.UserInfo commonUserInfo =
                com.ai.cloud.common.security.util.UserContextHolder.getUserInfo();
        if (commonUserInfo != null) {
            return commonUserInfo.getId();
        }

        // 尝试从请求上下文获取
        RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
        if (requestAttributes != null) {
            return (Long)
                    requestAttributes.getAttribute(
                            Constants.USER_ID_CLAIM, RequestAttributes.SCOPE_REQUEST);
        }

        return null;
    }

    /**
     * 获取当前用户ID（兼容旧方法名）
     *
     * @return 用户ID
     */
    public static Long getCurrentUserId() {

        UserInfo userInfo = getCurrentUser();
        return userInfo != null ? userInfo.getId() : null;
    }

    /**
     * 获取当前用户名
     *
     * @return 用户名
     */
    public static String getUsername() {

        UserInfo userInfo = USER_CONTEXT.get();
        if (userInfo != null) {
            return userInfo.getUsername();
        }

        // 尝试从请求上下文获取
        RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
        if (requestAttributes != null) {
            return (String)
                    requestAttributes.getAttribute(
                            Constants.CURRENT_USER, RequestAttributes.SCOPE_REQUEST);
        }

        return null;
    }

    /**
     * 获取当前用户名（兼容旧方法名）
     *
     * @return 用户名
     */
    public static String getCurrentUsername() {

        UserInfo userInfo = getCurrentUser();
        return userInfo != null ? userInfo.getUsername() : null;
    }

    /**
     * 检查当前用户是否为管理员
     *
     * @return 是否为管理员
     */
    public static boolean isAdmin() {

        UserInfo userInfo = USER_CONTEXT.get();
        if (userInfo != null) {
            return Boolean.TRUE.equals(userInfo.getIsAdmin());
        }

        // 从请求上下文获取的用户信息无法直接判断是否为管理员
        return false;
    }

    /**
     * 检查当前用户是否具有指定角色（兼容旧方法名）
     *
     * @param role 角色名称
     * @return 是否具有该角色
     */
    public static boolean hasRole(String role) {

        UserInfo userInfo = getCurrentUser();
        return userInfo != null && userInfo.hasRole(role);
    }

    /** 清除当前用户信息 */
    public static void clear() {

        USER_CONTEXT.remove();
    }

    /** 重置用户上下文（与clear相同功能，提供更明确的方法名） */
    public static void reset() {

        USER_CONTEXT.remove();
    }

    /**
     * 判断是否存在当前用户信息
     *
     * @return 是否存在用户信息
     */
    public static boolean hasUserInfo() {

        return USER_CONTEXT.get() != null || getUserInfoFromRequest() != null;
    }

    /** 从请求上下文中获取用户信息 */
    private static UserInfo getUserInfoFromRequest() {

        RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
        if (requestAttributes != null) {
            String username =
                    (String)
                            requestAttributes.getAttribute(
                                    Constants.CURRENT_USER, RequestAttributes.SCOPE_REQUEST);
            Long userId =
                    (Long)
                            requestAttributes.getAttribute(
                                    Constants.USER_ID_CLAIM, RequestAttributes.SCOPE_REQUEST);

            if (username != null && userId != null) {
                UserInfo userInfo = new UserInfo();
                userInfo.setId(userId);
                userInfo.setUsername(username);
                return userInfo;
            }
        }
        return null;
    }

    /** 包装Runnable以传递用户上下文 */
    public static Runnable wrap(Runnable runnable) {

        return TtlRunnable.get(runnable);
    }

    /** 包装Callable以传递用户上下文 */
    public static <T> Callable<T> wrap(Callable<T> callable) {

        return TtlCallable.get(callable);
    }
}
