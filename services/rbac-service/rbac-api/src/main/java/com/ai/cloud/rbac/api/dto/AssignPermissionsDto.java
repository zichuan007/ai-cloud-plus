package com.ai.cloud.rbac.api.dto;

import java.util.List;

import lombok.Data;

/**
 * 分配权限请求DTO
 *
 * @author libin
 * @version V1.0
 * @since 2026-05-14
 */
@Data
public class AssignPermissionsDto {

    /** 菜单ID列表 */
    private List<Long> menuIds;
}
