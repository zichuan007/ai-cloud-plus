package com.ai.cloud.rbac.api.dto;

import java.util.List;

import lombok.Data;

/**
 * 角色数据权限 DTO
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-17 00:00
 */
@Data
public class RoleDataScopeDTO {
    /** 角色 ID */
    private Long roleId;

    /** 数据范围 (1:全部 2:本部门 3:本部门及下级 4:仅本人 5:自定义) */
    private Integer dataScope;

    /** 自定义部门 ID 列表 (仅 dataScope=5 时有效) */
    private List<Long> deptIds;
}
