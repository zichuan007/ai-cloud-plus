package com.ai.cloud.workflow.api.vo;

import java.util.Map;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 启动流程请求对象 用于启动新的流程实例
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InitiateProcessRequest {

    @NotBlank(message = "流程定义KEY不能为空")
    private String processDefinitionKey;

    private String businessKey;

    @NotNull(message = "发起人ID不能为空")
    private Long initiatorId;

    private String initiatorName;

    private String priority; // LOW, MEDIUM, HIGH, URGENT

    private Object businessData;

    private Map<String, Object> variables;

    @NotNull(message = "租户ID不能为空")
    private Long tenantId;
}
