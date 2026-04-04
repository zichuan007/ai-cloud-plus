package com.ai.cloud.rbac.dao.entity;

import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户信息实体类 用于在TTL中传递用户上下文信息
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserInfo implements Serializable {

    /** 用户ID */
    private Long id;

    /** 用户名 */
    private String username;

    /** 昵称 */
    private String nickname;

    /** 邮箱 */
    private String email;

    /** 手机号 */
    private String phone;

    /** 头像 */
    private String avatar;

    /** 性别：0-未知，1-男，2-女 */
    private Integer gender;

    /** 状态：0-禁用，1-启用 */
    private Integer status;

    /** 部门ID */
    private Long deptId;

    /** 角色ID（逗号分隔多个角色） */
    private String roleIds;

    /** 是否是管理员 */
    private Boolean isAdmin;

    /** 检查用户是否具有指定角色 */
    public boolean hasRole(String roleCode) {
        if (roleIds == null || roleCode == null) {
            return false;
        }
        return roleIds.contains(roleCode);
    }

    /** 检查用户是否已启用 */
    public boolean isEnabled() {
        return status != null && status.equals(1);
    }
}
