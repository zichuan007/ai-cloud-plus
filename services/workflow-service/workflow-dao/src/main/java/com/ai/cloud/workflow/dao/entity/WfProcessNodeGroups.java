package com.ai.cloud.workflow.dao.entity;

import java.math.BigDecimal;

import com.baomidou.mybatisplus.annotation.*;

import com.ai.cloud.common.core.entity.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 工作流流程节点审批组关联实体类 对应数据库表 wf_process_node_groups，用于关联流程定义中的节点与审批组
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("wf_process_node_groups")
public class WfProcessNodeGroups extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 流程定义Key */
    @TableField("process_definition_key")
    private String processDefinitionKey;

    /** 节点ID */
    @TableField("node_id")
    private String nodeId;

    /** 节点名称 */
    @TableField("node_name")
    private String nodeName;

    /** 审批组ID */
    @TableField("approval_group_id")
    private Long approvalGroupId;

    /** 节点执行条件表达式 */
    @TableField("condition_expression")
    private String conditionExpression;

    /** 执行顺序 */
    @TableField("execution_order")
    private Integer executionOrder;

    /** 是否必需：0-否，1-是 */
    @TableField("is_required")
    private Integer isRequired;

    /** 自动审批阈值 */
    @TableField("auto_approve_threshold")
    private BigDecimal autoApproveThreshold;

    /** 超时分钟数 */
    @TableField("timeout_minutes")
    private Integer timeoutMinutes;

    /** 升级审批组ID */
    @TableField("escalation_group_id")
    private Long escalationGroupId;

    /** 租户ID */
    @TableField("tenant_id")
    private Long tenantId;
}
