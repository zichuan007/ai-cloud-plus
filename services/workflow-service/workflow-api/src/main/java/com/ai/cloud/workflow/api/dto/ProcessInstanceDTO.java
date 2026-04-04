package com.ai.cloud.workflow.api.dto;

import java.time.LocalDateTime;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 流程实例DTO
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProcessInstanceDTO {

    private String processInstanceId;

    private String processDefinitionKey;

    private String processDefinitionName;

    private String businessKey;

    private Long initiatorId;

    private String initiatorName;

    private String currentTaskId;

    private String currentTaskName;

    private String status; // RUNNING, COMPLETED, SUSPENDED, TERMINATED

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private Integer durationSeconds;

    private String priority; // LOW, MEDIUM, HIGH, URGENT

    private Double progressPercentage;

    private String businessDataSummary;

    private Map<String, Object> variables;

    private Long tenantId;
}
