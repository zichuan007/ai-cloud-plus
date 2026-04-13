package com.ai.cloud.workflow.dao.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.*;

import com.ai.cloud.common.core.entity.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 工作流权限系统集成映射实体类 对应数据库表 wf_permission_integration，用于存储外部权限系统与工作流内部用户、组、角色之间的映射关系
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("wf_permission_integration")
public class WfPermissionIntegration extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 来源系统，如HR_SYSTEM */
    @TableField("source_system")
    private String sourceSystem;

    /** 实体类型：USER-用户, ROLE-角色, DEPT-部门 */
    @TableField("entity_type")
    private String entityType;

    /** 源系统实体ID */
    @TableField("entity_id")
    private String entityId;

    /** 映射目标类型 */
    @TableField("target_type")
    private String targetType;

    /** 映射目标ID */
    @TableField("target_id")
    private Long targetId;

    /** 同步状态：ACTIVE-有效, INACTIVE-无效 */
    @TableField("sync_status")
    private String syncStatus;

    /** 最后同步时间 */
    @TableField("sync_time")
    private LocalDateTime syncTime;

    /** 租户ID */
    @TableField("tenant_id")
    private Long tenantId;
}
