package com.ai.cloud.workflow.api.vo;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 审批任务请求对象 用于处理任务的审批操作
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApproveTaskRequest {

    @NotBlank(message = "任务ID不能为空")
    private String taskId;

    @NotNull(message = "审批人ID不能为空")
    private Long approverId;

    private String approverName;

    private String comment;

    private Boolean cosignature = false;

    private Object businessData;

    @NotNull(message = "租户ID不能为空")
    private Long tenantId;

    @NotNull(message = "发起人ID不能为空")
    private Long initiatorId;

    private String initiatorName;

    private String processDefinitionKey;
}
