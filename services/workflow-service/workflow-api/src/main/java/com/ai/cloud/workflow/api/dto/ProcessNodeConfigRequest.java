package com.ai.cloud.workflow.api.dto;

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
    private Long groupId;

    /** 组类型：APPROVER-审批人, CC-抄送 */
    private String groupType;

    private String conditionExpression;

    @NotNull(message = "租户ID不能为空")
    private Long tenantId;

    private Long createdBy;
}
