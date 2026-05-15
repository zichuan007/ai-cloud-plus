package com.ai.cloud.rbac.config;

import java.util.Arrays;
import java.util.List;

import org.springframework.stereotype.Component;

import com.ai.cloud.common.security.permission.PermissionMapping;
import com.ai.cloud.common.security.permission.PermissionRegistry;

/**
 * RBAC 服务权限注册表 集中声明本服务所有受保护接口的 URL→权限映射
 *
 * <p>未在此注册的接口默认放行（登录即可访问），如查看详情、当前用户菜单等
 *
 * @author libin
 * @version V1.0
 * @since 2026-05-14
 */
@Component
public class RbacPermissionRegistry implements PermissionRegistry {

    @Override
    public List<PermissionMapping> getMappings() {
        return Arrays.asList(
                // ==================== 用户管理 ====================
                new PermissionMapping("/rbac/users/page", "GET", "sys:user:list"),
                new PermissionMapping("/rbac/users/batch", "POST", "sys:user:add"),
                new PermissionMapping("/rbac/users/{id}", "PUT", "sys:user:edit"),
                new PermissionMapping("/rbac/users/batch-delete", "POST", "sys:user:delete"),
                new PermissionMapping("/rbac/users/{id}/password", "PUT", "sys:user:resetPwd"),
                new PermissionMapping("/rbac/users/{id}/roles", "PUT", "sys:user:assignRole"),

                // ==================== 角色管理 ====================
                new PermissionMapping("/rbac/roles/page", "GET", "sys:role:list"),
                new PermissionMapping("/rbac/roles/batch", "POST", "sys:role:add"),
                new PermissionMapping("/rbac/roles/{id}", "PUT", "sys:role:edit"),
                new PermissionMapping("/rbac/roles/{id}", "DELETE", "sys:role:delete"),
                new PermissionMapping("/rbac/roles/batch-delete", "POST", "sys:role:delete"),
                new PermissionMapping("/rbac/roles/dataScope", "PUT", "sys:role:dataScope"),
                new PermissionMapping("/rbac/roles/{id}/permissions", "PUT", "sys:role:assignPerm"),
                new PermissionMapping("/rbac/roles/{id}/users", "PUT", "sys:role:assignUser"),

                // ==================== 菜单管理 ====================
                new PermissionMapping("/rbac/menus", "POST", "sys:menu:add"),
                new PermissionMapping("/rbac/menus/batch", "POST", "sys:menu:add"),
                new PermissionMapping("/rbac/menus/{id}", "PUT", "sys:menu:edit"),
                new PermissionMapping("/rbac/menus/{id}", "DELETE", "sys:menu:delete"),
                new PermissionMapping("/rbac/menus/batch-delete", "POST", "sys:menu:delete"),

                // ==================== 部门管理 ====================
                new PermissionMapping("/rbac/depts", "POST", "sys:dept:add"),
                new PermissionMapping("/rbac/depts/{id}", "PUT", "sys:dept:edit"),
                new PermissionMapping("/rbac/depts/{id}", "DELETE", "sys:dept:delete"),
                new PermissionMapping("/rbac/depts/batch-delete", "POST", "sys:dept:delete"),

                // ==================== 系统配置 ====================
                new PermissionMapping("/rbac/system/configs", "GET", "sys:config:list"),
                new PermissionMapping("/rbac/system/configs", "POST", "sys:config:edit"),
                new PermissionMapping("/rbac/system/configs/test-email", "POST", "sys:config:test"),
                new PermissionMapping("/rbac/system/configs/test-sms", "POST", "sys:config:test"),

                // ==================== 操作日志 ====================
                new PermissionMapping("/rbac/system/operation-logs", "GET", "sys:log:list"));
    }
}
