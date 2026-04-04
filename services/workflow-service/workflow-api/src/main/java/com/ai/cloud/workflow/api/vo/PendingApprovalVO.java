package com.ai.cloud.workflow.api.vo;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 待审批任务值对象
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PendingApprovalVO {

    private String taskId;

    private String processInstanceId;

    private String processDefinitionKey;

    private String processDefinitionName;

    private String nodeName;

    private String initiatorName;

    private LocalDateTime createTime;

    private LocalDateTime dueTime;

    private String priority;

    private String businessDataSummary;
}
