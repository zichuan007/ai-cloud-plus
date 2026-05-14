package com.ai.cloud.workflow.gateway.dto;

import java.time.LocalDateTime;

import lombok.Builder;
import lombok.Data;

/**
 * 历史任务详情 DTO 隔离 Flowable 原生类型，供业务层使用
 *
 * @author libin
 * @version V1.0
 * @since 2026-05-02
 */
@Data
@Builder
public class HistoricTaskDetail {

    /** 任务 ID */
    private String taskId;

    /** 任务定义 Key (BPMN 节点 ID) */
    private String taskDefinitionKey;

    /** 任务名称 */
    private String taskName;

    /** 任务描述 */
    private String description;

    /** 办理人 ID */
    private String assignee;

    /** 流程实例 ID */
    private String processInstanceId;

    /** 流程定义 Key */
    private String processDefinitionKey;

    /** 执行流 ID */
    private String executionId;

    /** 任务创建时间 */
    private LocalDateTime createTime;

    /** 任务完成时间 */
    private LocalDateTime endTime;

    /** 任务持续时间 (毫秒) */
    private Long durationInMillis;

    /** 删除原因 */
    private String deleteReason;

    /** 租户 ID */
    private String tenantId;
}
