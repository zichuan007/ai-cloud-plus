package com.ai.cloud.workflow.service.impl;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.ai.cloud.workflow.service.WebhookService;

import lombok.extern.slf4j.Slf4j;

/**
 * Webhook 回调服务实现类 异步发送 HTTP 请求通知外部系统
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-12
 */
@Slf4j
@Service
public class WebhookServiceImpl implements WebhookService {

    /** 存储流程定义与 Webhook URL 的映射 */
    private static final Map<String, String> WEBHOOK_REGISTRY = new ConcurrentHashMap<>();

    @Override
    @Async
    public void sendEvent(String eventType, String processInstanceId, Map<String, Object> payload) {
        log.info("发送 Webhook 事件: 类型={}, 实例ID={}", eventType, processInstanceId);

        // TODO: 实际实现中应使用 RestTemplate/WebClient 发送 POST 请求
        // 此处仅记录日志，避免阻塞主流程
        log.debug("Webhook Payload: {}", payload);
    }

    @Override
    public void registerWebhook(String processDefinitionKey, String webhookUrl) {
        log.info("注册 Webhook: 流程={}, URL={}", processDefinitionKey, webhookUrl);
        WEBHOOK_REGISTRY.put(processDefinitionKey, webhookUrl);
    }
}
