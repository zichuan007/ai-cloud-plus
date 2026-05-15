package com.ai.cloud.rbac.api.dto;

import java.util.List;

import javax.validation.constraints.NotEmpty;

import lombok.Data;

/**
 * 分配角色请求DTO
 *
 * @author libin
 * @version V1.0
 * @since 2026-05-14
 */
@Data
public class AssignRolesDto {

    /** 角色ID列表 */
    @NotEmpty(message = "角色ID列表不能为空")
    private List<Long> roleIds;
}
