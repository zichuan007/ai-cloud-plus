package com.ai.cloud.workflow.service;

import java.util.Map;

/**
 * Webhook 回调服务 流程状态变更时通知外部系统
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-12
 */
public interface WebhookService {

    /**
     * 发送流程事件通知
     *
     * @param eventType 事件类型 (PROCESS_STARTED, TASK_COMPLETED, etc.)
     * @param processInstanceId 流程实例ID
     * @param payload 事件数据
     */
    void sendEvent(String eventType, String processInstanceId, Map<String, Object> payload);

    /**
     * 注册 Webhook 地址
     *
     * @param processDefinitionKey 流程定义KEY
     * @param webhookUrl Webhook URL
     */
    void registerWebhook(String processDefinitionKey, String webhookUrl);
}
