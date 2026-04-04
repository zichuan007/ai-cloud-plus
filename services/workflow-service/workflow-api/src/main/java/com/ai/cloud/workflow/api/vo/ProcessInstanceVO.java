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
 * @since 2026-04-02 01:20
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProcessInstanceVO {

    private String processInstanceId;

    private String processDefinitionKey;

    private String processDefinitionName;

    private Long initiatorId;

    private String initiatorName;

    private String businessKey;

    private String businessDataSummary;

    private String currentTaskId;

    private String currentTaskName;

    private String currentAssigneeIds;

    private String currentAssigneeNames;

    private String status; // RUNNING, COMPLETED, SUSPENDED, TERMINATED

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private Integer durationSeconds;

    private String priority; // LOW, MEDIUM, HIGH, URGENT

    private BigDecimal progressPercentage;
}
