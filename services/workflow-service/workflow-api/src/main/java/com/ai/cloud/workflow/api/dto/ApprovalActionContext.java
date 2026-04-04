package com.ai.cloud.workflow.api.dto;

import java.time.LocalDateTime;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 审批动作上下文 DTO
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApprovalActionContext {

    private String processInstanceId;

    private String executionId;

    private String taskId;

    private String nodeId;

    private String nodeName;

    private Long initiatorId;

    private String initiatorName;

    private Long approverId;

    private String approverName;

    private String approvalAction; // APPROVE, REJECT, REDIRECT, DELEGATE

    private String approvalComment;

    private String attachmentUrls;

    private LocalDateTime approvalTime;

    private Integer durationSeconds;

    private String previousTaskStatus;

    private String currentTaskStatus;

    private String businessDataSnapshot;

    private Long tenantId;

    private Map<String, Object> variables;
}
