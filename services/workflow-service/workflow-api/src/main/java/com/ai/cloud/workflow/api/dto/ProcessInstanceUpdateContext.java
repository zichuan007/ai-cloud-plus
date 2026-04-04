package com.ai.cloud.workflow.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 流程实例更新上下文 DTO
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProcessInstanceUpdateContext {

    private String processInstanceId;

    private String currentTaskId;

    private String currentTaskName;

    private String currentAssigneeIds;

    private String currentAssigneeNames;

    private String status; // RUNNING, COMPLETED, SUSPENDED, TERMINATED, REJECTED

    private java.math.BigDecimal progressPercentage;

    private java.time.LocalDateTime endTime;

    private Integer durationSeconds;

    private String variablesSnapshot;
}
