package com.ai.cloud.workflow.dao.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.*;

import com.ai.cloud.common.core.entity.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 工作流用户动态角色实体类 对应数据库表 wf_user_dynamic_roles，存储用户在特定流程中的动态角色分配
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("wf_user_dynamic_roles")
public class WfUserDynamicRoles extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 用户ID */
    @TableField("user_id")
    private Long userId;

    /** 角色类型：TEMPORARY-临时,CONDITIONAL-条件驱动,BUSINESS-业务相关 */
    @TableField("role_type")
    private String roleType;

    /** 角色编码 */
    @TableField("role_code")
    private String roleCode;

    /** 角色名称 */
    @TableField("role_name")
    private String roleName;

    /** 业务条件表达式，用于动态判断用户是否具备此角色 */
    @TableField("business_condition")
    private String businessCondition;

    /** 有效开始时间 */
    @TableField("valid_from")
    private LocalDateTime validFrom;

    /** 有效结束时间 */
    @TableField("valid_to")
    private LocalDateTime validTo;

    /** 状态：0-禁用，1-启用 */
    @TableField("status")
    private Integer status;

    /** 租户ID */
    @TableField("tenant_id")
    private Long tenantId;
}
