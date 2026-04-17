package com.ai.cloud.workflow.api.vo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 流程实例值对象
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-17 00:00
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProcessInstanceVO {

    /** 流程实例唯一标识ID */
    private String processInstanceId;

    /** 流程定义标识Key */
    private String processDefinitionKey;

    /** 流程定义名称 */
    private String processDefinitionName;

    /** 流程发起人用户ID */
    private Long initiatorId;

    /** 流程发起人姓名 */
    private String initiatorName;

    /** 关联业务数据主键 */
    private String businessKey;

    /** 业务数据摘要信息 */
    private String businessDataSummary;

    /** 当前待办任务ID */
    private String currentTaskId;

    /** 当前待办任务名称 */
    private String currentTaskName;

    /** 当前处理人ID列表(逗号分隔) */
    private String currentAssigneeIds;

    /** 当前处理人姓名列表(逗号分隔) */
    private String currentAssigneeNames;

    /** 流程状态 (RUNNING:运行中 COMPLETED:已完成 SUSPENDED:已挂起 TERMINATED:已终止) */
    private String status;

    /** 流程启动时间 */
    private LocalDateTime startTime;

    /** 流程结束时间 */
    private LocalDateTime endTime;

    /** 流程总耗时(秒) */
    private Integer durationSeconds;

    /** 流程优先级 (LOW:低 MEDIUM:中 HIGH:高 URGENT:紧急) */
    private String priority;

    /** 流程进度百分比 (0-100) */
    private BigDecimal progressPercentage;
}
