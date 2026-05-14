package com.ai.cloud.workflow.interceptor;

import java.util.Map;

import lombok.Builder;
import lombok.Data;

/**
 * 任务上下文对象 封装任务执行时的关键信息，供拦截器使用
 *
 * @author libin
 * @version V1.0
 * @since 2026-05-02
 */
@Data
@Builder
public class TaskContext {

    /** 任务 ID */
    private String taskId;

    /** 任务定义 Key (BPMN 节点 ID) */
    private String taskDefinitionKey;

    /** 任务名称 */
    private String taskName;

    /** 流程实例 ID */
    private String processInstanceId;

    /** 流程定义 Key */
    private String processDefinitionKey;

    /** 办理人 ID */
    private String assignee;

    /** 流程变量 */
    private Map<String, Object> variables;

    /** 发起人 ID */
    private Long initiatorId;

    /** 发起人姓名 */
    private String initiatorName;
}
