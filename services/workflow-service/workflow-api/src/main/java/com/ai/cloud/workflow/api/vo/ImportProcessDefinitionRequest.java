package com.ai.cloud.workflow.api.vo;

import lombok.Data;

/**
 * 流程定义导入请求VO 用于接收BPMN文件导入请求参数
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-03
 */
@Data
public class ImportProcessDefinitionRequest {

    private String processDefinitionKey;

    private String processDefinitionName;

    private String description;

    private Long tenantId;

    private String category;
}
