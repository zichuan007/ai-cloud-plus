package com.ai.cloud.workflow.api.vo;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 已审批记录值对象
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApprovedRecordVO {

    private String taskId;

    private String processInstanceId;

    private String processDefinitionKey;

    private String processDefinitionName;

    private String nodeName;

    private String initiatorName;

    private String approvalAction; // APPROVE, REJECT, REDIRECT, DELEGATE

    private String approvalComment;

    private LocalDateTime approvalTime;

    private Integer durationSeconds;
}
