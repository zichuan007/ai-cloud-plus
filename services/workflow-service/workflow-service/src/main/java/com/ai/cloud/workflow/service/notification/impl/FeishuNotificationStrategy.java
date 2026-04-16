package com.ai.cloud.workflow.service.notification.impl;

import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import com.ai.cloud.workflow.service.notification.NotificationChannel;
import com.ai.cloud.workflow.service.notification.NotificationResult;

/**
 * 飞书通知渠道实现 支持通过飞书开放平台 API 发送消息
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-11
 */
@Component
public class FeishuNotificationStrategy implements NotificationChannel {

    private static final Logger log = LoggerFactory.getLogger(FeishuNotificationStrategy.class);
    private final WebClient webClient = WebClient.create();

    @Override
    public String getChannelCode() {
        return "feishu";
    }

    @Override
    public NotificationResult send(
            String receiverId, String title, String content, Map<String, Object> config) {
        try {
            String appId = (String) config.get("app_id");
            String appSecret = (String) config.get("app_secret");

            if (appId == null || appSecret == null) {
                return NotificationResult.failure("飞书 App ID 或 Secret 未配置");
            }

            // 1. 获取 tenant_access_token
            String token = getTenantAccessToken(appId, appSecret);
            if (token == null) {
                return NotificationResult.failure("获取飞书 Token 失败");
            }

            // 2. 发送消息
            String response =
                    webClient
                            .post()
                            .uri("https://open.feishu.cn/open-apis/message/v4/send/")
                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                            .contentType(MediaType.APPLICATION_JSON)
                            .bodyValue(buildFeishuMessage(receiverId, title, content))
                            .retrieve()
                            .bodyToMono(String.class)
                            .block();

            log.info("飞书通知发送成功: receiver={}, response={}", receiverId, response);
            return NotificationResult.success(response);
        } catch (Exception e) {
            log.error("飞书通知发送失败", e);
            return NotificationResult.failure(e.getMessage());
        }
    }

    @Override
    public boolean validateConfig(Map<String, Object> config) {
        return config.containsKey("app_id") && config.containsKey("app_secret");
    }

    /** 获取 tenant_access_token */
    private String getTenantAccessToken(String appId, String appSecret) {
        try {
            Map<String, String> body = new HashMap<>();
            body.put("app_id", appId);
            body.put("app_secret", appSecret);

            String response =
                    webClient
                            .post()
                            .uri(
                                    "https://open.feishu.cn/open-apis/auth/v3/tenant_access_token/internal")
                            .contentType(MediaType.APPLICATION_JSON)
                            .bodyValue(body)
                            .retrieve()
                            .bodyToMono(String.class)
                            .block();

            // 简单解析 token（实际项目建议使用 JSON 解析库）
            if (response != null && response.contains("tenant_access_token")) {
                int start = response.indexOf("\"tenant_access_token\":\"") + 24;
                int end = response.indexOf("\"", start);
                return response.substring(start, end);
            }
            return null;
        } catch (Exception e) {
            log.error("获取飞书 Token 失败", e);
            return null;
        }
    }

    /** 构建飞书消息体 */
    private Map<String, Object> buildFeishuMessage(
            String receiverId, String title, String content) {
        Map<String, Object> titleMap = new HashMap<>();
        titleMap.put("tag", "plain_text");
        titleMap.put("content", title);

        Map<String, Object> header = new HashMap<>();
        header.put("title", titleMap);

        Map<String, Object> text = new HashMap<>();
        text.put("tag", "lark_md");
        text.put("content", content);

        Map<String, Object> element = new HashMap<>();
        element.put("tag", "div");
        element.put("text", text);

        Map<String, Object> feishuContent = new HashMap<>();
        feishuContent.put("header", header);
        feishuContent.put("elements", new Object[] {element});

        Map<String, Object> message = new HashMap<>();
        message.put("receive_id", receiverId);
        message.put("msg_type", "interactive");
        message.put("content", feishuContent);

        return message;
    }
}
