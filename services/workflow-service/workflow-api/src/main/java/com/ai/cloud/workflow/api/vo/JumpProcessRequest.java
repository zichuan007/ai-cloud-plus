package com.ai.cloud.workflow.api.vo;

import javax.validation.constraints.NotBlank;

import lombok.Data;

/**
 * 流程跳转请求 DTO (自由流)
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-12
 */
@Data
public class JumpProcessRequest {

    /** 流程实例ID */
    @NotBlank(message = "流程实例ID不能为空")
    private String processInstanceId;

    /** 当前节点ID */
    @NotBlank(message = "当前节点ID不能为空")
    private String currentNodeId;

    /** 目标节点ID */
    @NotBlank(message = "目标节点ID不能为空")
    private String targetNodeId;

    /** 跳转原因 */
    private String reason;
}
