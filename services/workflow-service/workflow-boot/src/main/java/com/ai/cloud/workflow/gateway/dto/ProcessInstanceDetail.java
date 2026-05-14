package com.ai.cloud.workflow.gateway.dto;

import java.time.LocalDateTime;

import lombok.Builder;
import lombok.Data;

/**
 * 流程实例详情 DTO 隔离 Flowable 原生类型，供业务层使用
 *
 * @author libin
 * @version V1.0
 * @since 2026-05-02
 */
@Data
@Builder
public class ProcessInstanceDetail {

    /** 流程实例 ID */
    private String processInstanceId;

    /** 流程定义 Key */
    private String processDefinitionKey;

    /** 流程定义 ID */
    private String processDefinitionId;

    /** 业务 Key */
    private String businessKey;

    /** 发起人 ID */
    private String startUserId;

    /** 启动时间 */
    private LocalDateTime startTime;

    /** 结束时间 */
    private LocalDateTime endTime;

    /** 流程状态: RUNNING/SUSPENDED/COMPLETED/TERMINATED */
    private String status;

    /** 是否挂起 */
    private boolean suspended;

    /** 租户 ID */
    private String tenantId;
}
