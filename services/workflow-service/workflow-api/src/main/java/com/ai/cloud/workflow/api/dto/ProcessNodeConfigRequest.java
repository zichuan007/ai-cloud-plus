package com.ai.cloud.workflow.api.dto;

import java.math.BigDecimal;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 流程节点配置请求 DTO
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProcessNodeConfigRequest {

    @NotBlank(message = "流程定义KEY不能为空")
    private String processDefinitionKey;

    @NotBlank(message = "节点ID不能为空")
    private String nodeId;

    private String nodeName;

    @NotNull(message = "审批组ID不能为空")
    private Long approvalGroupId;

    private String conditionExpression;

    private Integer executionOrder;

    private Integer isRequired;

    private BigDecimal autoApproveThreshold;

    private Integer timeoutMinutes;

    private Long escalationGroupId;

    @NotNull(message = "租户ID不能为空")
    private Long tenantId;

    private Long createdBy;
}
