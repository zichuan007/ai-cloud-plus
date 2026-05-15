package com.ai.cloud.common.security.util;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;

import com.alibaba.ttl.TransmittableThreadLocal;
import com.alibaba.ttl.TtlCallable;
import com.alibaba.ttl.TtlRunnable;

import com.ai.cloud.common.core.entity.UserInfo;

/**
 * 统一用户上下文持有者 使用 TransmittableThreadLocal (TTL) 确保在线程池和异步场景中也能正确传递用户信息
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-10
 */
public class UserContextHolder {

    /** 使用 TransmittableThreadLocal 存储用户信息 支持异步线程池上下文传递 */
    private static final TransmittableThreadLocal<UserInfo> USER_INFO_HOLDER =
            new TransmittableThreadLocal<>();

    /**
     * 设置用户信息到上下文中
     *
     * @param userInfo 用户信息
     */
    public static void setUserInfo(UserInfo userInfo) {
        USER_INFO_HOLDER.set(userInfo);
    }

    /**
     * 获取当前用户信息
     *
     * @return 用户信息，如果不存在则返回 null
     */
    public static UserInfo getUserInfo() {
        return USER_INFO_HOLDER.get();
    }

    /**
     * 获取当前用户 ID
     *
     * @return 用户 ID，如果不存在则返回 null
     */
    public static Long getCurrentUserId() {
        UserInfo userInfo = getUserInfo();
        return userInfo != null ? userInfo.getId() : null;
    }

    /**
     * 获取当前用户名
     *
     * @return 用户名，如果不存在则返回 null
     */
    public static String getCurrentUsername() {
        UserInfo userInfo = getUserInfo();
        return userInfo != null ? userInfo.getUsername() : null;
    }

    /**
     * 获取当前用户的数据权限范围 1=全部，2=本部门，3=本部门及以下，4=仅本人，5=自定义
     *
     * @return 数据权限范围，未登录默认 4 (仅本人)
     */
    public static Integer getDataScope() {
        UserInfo userInfo = getUserInfo();
        return userInfo != null && userInfo.getDataScope() != null ? userInfo.getDataScope() : 4;
    }

    /**
     * 获取当前用户的部门 ID
     *
     * @return 部门 ID，如果不存在则返回 null
     */
    public static Long getCurrentDeptId() {
        UserInfo userInfo = getUserInfo();
        return userInfo != null ? userInfo.getDeptId() : null;
    }

    /**
     * 获取当前用户数据权限关联的部门 ID 列表 仅当 dataScope=3 (本部门及下级) 或 dataScope=5 (自定义) 时有效
     *
     * @return 部门 ID 列表，如果不存在则返回 null
     */
    public static List<Long> getDataScopeDeptIds() {
        UserInfo userInfo = getUserInfo();
        return userInfo != null ? userInfo.getDataScopeDeptIds() : null;
    }

    /**
     * 获取当前用户权限集合
     *
     * @return 权限集合，如果不存在则返回空集合
     */
    public static Set<String> getPermissions() {
        UserInfo userInfo = getUserInfo();
        if (userInfo != null && userInfo.getPermissions() != null) {
            return userInfo.getPermissions();
        }
        return Collections.emptySet();
    }

    /**
     * 检查当前用户是否拥有指定权限
     *
     * @param permission 权限标识
     * @return 是否拥有该权限
     */
    public static boolean hasPermission(String permission) {
        UserInfo userInfo = getUserInfo();
        if (userInfo == null) {
            return false;
        }
        if (Boolean.TRUE.equals(userInfo.getIsAdmin())) {
            return true;
        }
        return userInfo.hasPermission(permission);
    }

    /** 清除用户上下文 必须在请求结束或异步任务完成后调用，防止内存泄漏 */
    public static void clear() {
        USER_INFO_HOLDER.remove();
    }

    /**
     * 包装 Runnable 以传递用户上下文 用于异步线程池执行任务
     *
     * @param runnable 原始 Runnable
     * @return 包装后的 Runnable
     */
    public static Runnable wrap(Runnable runnable) {
        return TtlRunnable.get(runnable);
    }

    /**
     * 包装 Callable 以传递用户上下文 用于异步线程池执行有返回值的任务
     *
     * @param callable 原始 Callable
     * @param <T> 返回值类型
     * @return 包装后的 Callable
     */
    public static <T> Callable<T> wrap(Callable<T> callable) {
        return TtlCallable.get(callable);
    }
}
