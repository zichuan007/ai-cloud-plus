package com.ai.cloud.workflow.api.vo;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import lombok.Data;

/**
 * 流程撤回请求 DTO
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-12
 */
@Data
public class RecallProcessRequest {

    /** 流程实例ID */
    @NotBlank(message = "流程实例ID不能为空")
    private String processInstanceId;

    /** 发起人ID */
    @NotNull(message = "发起人ID不能为空")
    private Long initiatorId;

    /** 撤回原因 */
    private String reason;
}
