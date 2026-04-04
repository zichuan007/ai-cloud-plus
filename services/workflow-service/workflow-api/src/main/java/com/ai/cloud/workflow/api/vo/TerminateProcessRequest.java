package com.ai.cloud.workflow.api.vo;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 终止流程请求对象 用于强制终止流程实例
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TerminateProcessRequest {

    @NotBlank(message = "流程实例ID不能为空")
    private String processInstanceId;

    private String reason;

    @NotNull(message = "操作人ID不能为空")
    private Long operatorId;

    private String operatorName;

    @NotNull(message = "租户ID不能为空")
    private Long tenantId;
}
