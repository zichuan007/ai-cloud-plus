package com.ai.cloud.workflow.dao.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 工作流流程实例查询视图实体类 对应数据库表 wf_process_instances_view，提供流程实例的综合查询视图
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("wf_process_instances_view")
public class WfProcessInstancesView implements Serializable {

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

    /** 发起人ID */
    @TableField("initiator_id")
    private Long initiatorId;

    /** 发起人名称 */
    @TableField("initiator_name")
    private String initiatorName;

    /** 业务Key */
    @TableField("business_key")
    private String businessKey;

    /** 业务数据摘要 */
    @TableField("business_data_summary")
    private String businessDataSummary;

    /** 当前任务ID */
    @TableField("current_task_id")
    private String currentTaskId;

    /** 当前任务名称 */
    @TableField("current_task_name")
    private String currentTaskName;

    /** 当前处理人ID（逗号分隔） */
    @TableField("current_assignee_ids")
    private String currentAssigneeIds;

    /** 当前处理人名称（逗号分隔） */
    @TableField("current_assignee_names")
    private String currentAssigneeNames;

    /** 流程实例状态：RUNNING-运行中,COMPLETED-已完成,SUSPENDED-已挂起,TERMINATED-已终止,CANCELED-已取消 */
    @TableField("status")
    private String status;

    /** 开始时间 */
    @TableField("start_time")
    private LocalDateTime startTime;

    /** 结束时间 */
    @TableField("end_time")
    private LocalDateTime endTime;

    /** 流程时长（秒） */
    @TableField("duration_seconds")
    private Integer durationSeconds;

    /** 流程优先级：LOW-低,MEDIUM-中,HIGH-高,URGENT-紧急 */
    @TableField("priority")
    private String priority;

    /** 进度百分比 */
    @TableField("progress_percentage")
    private BigDecimal progressPercentage;

    /** 流程变量快照（JSON） */
    @TableField("variables_snapshot")
    private String variablesSnapshot;

    /** 创建人ID */
    @TableField("created_by")
    private Long createdBy;

    /** 创建时间 */
    @TableField(value = "created_time", fill = FieldFill.INSERT)
    private LocalDateTime createdTime;

    /** 更新人ID */
    @TableField("updated_by")
    private Long updatedBy;

    /** 更新时间 */
    @TableField(value = "updated_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;

    /** 租户ID */
    @TableField("tenant_id")
    private Long tenantId;
}
