package com.ai.cloud.common.core.entity;

import java.io.Serializable;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 通用用户信息实体 用于在不同服务间传递用户信息，避免循环依赖
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-10
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 用户 ID */
    private Long id;

    /** 用户名 */
    private String username;

    /** 用户昵称 */
    private String nickname;

    /** 用户邮箱 */
    private String email;

    /** 用户手机号 */
    private String phone;

    /** 用户头像 */
    private String avatar;

    /** 性别：0-未知，1-男，2-女 */
    private Integer gender;

    /** 状态：0-禁用，1-启用 */
    private Integer status;

    /** 部门 ID */
    private Long deptId;

    /** 数据权限范围 (1:全部 2:本部门 3:本部门及下级 4:仅本人 5:自定义) */
    private Integer dataScope;

    /** 数据权限关联的部门 ID 列表 (仅 dataScope=3 或 5 时有效) */
    private List<Long> dataScopeDeptIds;

    /** 角色编码列表（逗号分隔，如 ADMIN,MANAGER） */
    private String roleCodes;

    /** 用户权限标识集合 (如 sys:user:list, sys:role:delete)，管理员为 ["*"] */
    private Set<String> permissions;

    /** 是否是管理员 */
    private Boolean isAdmin;

    /** 租户 ID */
    private Long tenantId;

    /**
     * 检查用户是否具有指定角色
     *
     * @param roleCode 角色编码
     * @return 是否具有该角色
     */
    public boolean hasRole(String roleCode) {
        if (roleCodes == null || roleCode == null) {
            return false;
        }
        return Arrays.asList(roleCodes.split(",")).contains(roleCode);
    }

    /**
     * 检查用户是否拥有指定权限
     *
     * @param permission 权限标识
     * @return 是否拥有该权限
     */
    public boolean hasPermission(String permission) {
        if (permissions == null || permission == null) {
            return false;
        }
        if (permissions.contains("*")) {
            return true;
        }
        return permissions.contains(permission);
    }

    /**
     * 检查用户是否已启用
     *
     * @return 是否启用
     */
    public boolean isEnabled() {
        return status != null && status.equals(1);
    }
}
