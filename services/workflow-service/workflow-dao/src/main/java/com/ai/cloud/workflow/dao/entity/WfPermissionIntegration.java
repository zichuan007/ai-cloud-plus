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

    /** 集成类型：HR_SYSTEM-人力资源系统,LDAP-LDAP目录,API-API接口,CUSTOM-自定义 */
    @TableField("integration_type")
    private String integrationType;

    /** 来源系统标识 */
    @TableField("source_system")
    private String sourceSystem;

    /** 实体类型：USER-用户,DEPT-部门,ROLE-角色,POSITION-职位 */
    @TableField("entity_type")
    private String entityType;

    /** 来源系统ID */
    @TableField("source_id")
    private String sourceId;

    /** 目标类型：WF_USER-工作流用户,WF_GROUP-工作流组,WF_ROLE-工作流角色 */
    @TableField("target_type")
    private String targetType;

    /** 目标ID */
    @TableField("target_id")
    private Long targetId;

    /** 同步状态：ACTIVE-激活,INACTIVE-停用,ERROR-错误,PENDING-待同步 */
    @TableField("sync_status")
    private String syncStatus;

    /** 最后同步时间 */
    @TableField("last_sync_time")
    private LocalDateTime lastSyncTime;

    /** 同步频率：HOURLY-小时,DAILY-天,MANUAL-手动 */
    @TableField("sync_frequency")
    private String syncFrequency;

    /** 配置参数（JSON格式） */
    @TableField("config_params")
    private String configParams;

    /** 租户ID */
    @TableField("tenant_id")
    private Long tenantId;
}
