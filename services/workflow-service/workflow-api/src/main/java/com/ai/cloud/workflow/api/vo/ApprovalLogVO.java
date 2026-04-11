package com.ai.cloud.workflow.api.vo;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 审批日志值对象
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApprovalLogVO {

    private String taskId;

    private String nodeName;

    private Long approverId;

    private String approverName;

    private String approvalAction; // APPROVE, REJECT, REDIRECT, DELEGATE

    private String approvalComment;

    private LocalDateTime approvalTime;

    private Integer durationSeconds;
}
