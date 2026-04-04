package com.ai.cloud.workflow.service;

/**
 * 自定义任务分配处理器接口 定義任务分配的核心方法，用于根据流程配置和业务数据动态分配任务
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
public interface CustomTaskAssignmentHandler {

    /**
     * 分配任务给合适的审批人 根据流程定义、节点配置和业务数据，从RBAC系统获取合适的审批人
     *
     * @param taskId 任务ID
     * @param processInstanceId 流程实例ID
     * @param taskDefinitionKey 任务定义KEY
     * @param businessData 业务数据
     */
    void assignTask(
            String taskId,
            String processInstanceId,
            String taskDefinitionKey,
            java.util.Map<String, Object> businessData);
}
