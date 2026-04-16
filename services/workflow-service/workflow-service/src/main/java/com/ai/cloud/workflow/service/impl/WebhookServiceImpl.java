package com.ai.cloud.workflow.service.impl;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.ai.cloud.workflow.service.WebhookService;

import lombok.RequiredArgsConstructor;

/**
 * Webhook 回调服务实现类 异步发送 HTTP 请求通知外部系统
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-12
 */
@Service
@RequiredArgsConstructor
public class WebhookServiceImpl implements WebhookService {

    private static final Logger log = LoggerFactory.getLogger(WebhookServiceImpl.class);

    /** 存储流程定义与 Webhook URL 的映射 */
    private static final Map<String, String> WEBHOOK_REGISTRY = new ConcurrentHashMap<>();

    private final RestTemplate restTemplate = new RestTemplate();

    @Override
    @Async
    public void sendEvent(String eventType, String processInstanceId, Map<String, Object> payload) {
        log.info("发送 Webhook 事件: 类型={}, 实例ID={}", eventType, processInstanceId);

        String webhookUrl = WEBHOOK_REGISTRY.get(eventType);
        if (webhookUrl == null || webhookUrl.isEmpty()) {
            log.warn("未找到 Webhook URL: eventType={}", eventType);
            return;
        }

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("X-Event-Type", eventType);
            headers.set("X-Process-Instance-Id", processInstanceId);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(payload, headers);

            ResponseEntity<String> response =
                    restTemplate.postForEntity(webhookUrl, request, String.class);

            if (response.getStatusCode().is2xxSuccessful()) {
                log.info("Webhook 发送成功: eventType={}, url={}", eventType, webhookUrl);
            } else {
                log.error(
                        "Webhook 发送失败: eventType={}, status={}",
                        eventType,
                        response.getStatusCode());
            }
        } catch (Exception e) {
            log.error("Webhook 发送异常: eventType={}, url={}", eventType, webhookUrl, e);
        }
    }

    @Override
    public void registerWebhook(String processDefinitionKey, String webhookUrl) {
        log.info("注册 Webhook: 流程={}, URL={}", processDefinitionKey, webhookUrl);
        WEBHOOK_REGISTRY.put(processDefinitionKey, webhookUrl);
    }
}
