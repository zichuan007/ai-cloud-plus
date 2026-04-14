package com.ai.cloud.workflow.api.vo;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 拒绝任务请求对象 用于处理任务的拒绝操作
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RejectTaskRequest {

    @NotBlank(message = "任务ID不能为空")
    private String taskId;

    // 审批人ID由后端从上下文自动填充，移除非空校验
    private Long approverId;

    private String approverName;

    private String comment;

    // 发起人ID由后端自动填充
    private Long initiatorId;

    private String initiatorName;

    @NotNull(message = "租户ID不能为空")
    private Long tenantId;

    private String processDefinitionKey;
}
