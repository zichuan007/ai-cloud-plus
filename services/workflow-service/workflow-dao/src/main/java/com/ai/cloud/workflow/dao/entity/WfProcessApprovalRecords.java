package com.ai.cloud.workflow.dao.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.*;

import com.ai.cloud.common.core.entity.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 工作流流程实例审批记录实体类 对应数据库表 wf_process_approval_records，存储流程中每个节点的审批操作记录
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("wf_process_approval_records")
public class WfProcessApprovalRecords extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 流程实例ID */
    @TableField("process_instance_id")
    private String processInstanceId;

    /** 流程定义Key */
    @TableField("process_definition_key")
    private String processDefinitionKey;

    /** 流程定义名称 */
    @TableField("process_definition_name")
    private String processDefinitionName;

    /** 执行实例ID */
    @TableField("execution_id")
    private String executionId;

    /** 任务ID */
    @TableField("task_id")
    private String taskId;

    /** 节点ID */
    @TableField("node_id")
    private String nodeId;

    /** 节点名称 */
    @TableField("node_name")
    private String nodeName;

    /** 发起人ID */
    @TableField("initiator_id")
    private Long initiatorId;

    /** 发起人名称 */
    @TableField("initiator_name")
    private String initiatorName;

    /** 审批人ID */
    @TableField("approver_id")
    private Long approverId;

    /** 审批人名称 */
    @TableField("approver_name")
    private String approverName;

    /** 审批操作：APPROVE-同意,REJECT-拒绝,REDIRECT-转办,DELEGATE-委派 */
    @TableField("approval_action")
    private String approvalAction;

    /** 审批意见 */
    @TableField("approval_comment")
    private String approvalComment;

    /** 附件URL列表（JSON数组） */
    @TableField("attachment_urls")
    private String attachmentUrls;

    /** 审批时间 */
    @TableField("approval_time")
    private LocalDateTime approvalTime;

    /** 审批耗时（秒） */
    @TableField("duration_seconds")
    private Integer durationSeconds;

    /** 前置任务状态 */
    @TableField("previous_task_status")
    private String previousTaskStatus;

    /** 当前任务状态 */
    @TableField("current_task_status")
    private String currentTaskStatus;

    /** 业务数据快照（JSON） */
    @TableField("business_data_snapshot")
    private String businessDataSnapshot;

    /** 租户ID */
    @TableField("tenant_id")
    private Long tenantId;

    /** 是否自动跳过: 0-否 1-是 */
    @TableField("is_auto_skip")
    private Integer isAutoSkip;

    /** 触发跳过的原任务ID */
    @TableField("source_task_id")
    private String sourceTaskId;
}
