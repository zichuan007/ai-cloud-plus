package com.ai.cloud.workflow.service.notification.impl;

import java.util.HashMap;
import java.util.Map;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import com.ai.cloud.workflow.service.notification.NotificationChannel;
import com.ai.cloud.workflow.service.notification.NotificationResult;

/**
 * 钉钉通知渠道实现 支持通过钉钉机器人 Webhook 发送消息
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-11
 */
@Component
public class DingtalkNotificationStrategy implements NotificationChannel {

    private static final Logger log = LoggerFactory.getLogger(DingtalkNotificationStrategy.class);
    private final WebClient webClient = WebClient.create();

    @Override
    public String getChannelCode() {
        return "dingtalk";
    }

    @Override
    public NotificationResult send(
            String receiverId, String title, String content, Map<String, Object> config) {
        try {
            String webhook = (String) config.get("webhook");
            String secret = (String) config.get("secret");

            if (webhook == null) {
                return NotificationResult.failure("钉钉 Webhook 未配置");
            }

            String signedUrl = signWebhook(webhook, secret);

            String response =
                    webClient
                            .post()
                            .uri(signedUrl)
                            .contentType(MediaType.APPLICATION_JSON)
                            .bodyValue(buildDingtalkMessage(title, content))
                            .retrieve()
                            .bodyToMono(String.class)
                            .block();

            log.info("钉钉通知发送成功: receiver={}", receiverId);
            return NotificationResult.success(response);
        } catch (Exception e) {
            log.error("钉钉通知发送失败", e);
            return NotificationResult.failure(e.getMessage());
        }
    }

    @Override
    public boolean validateConfig(Map<String, Object> config) {
        return config.containsKey("webhook");
    }

    /** 钉钉 Webhook 签名 */
    private String signWebhook(String webhook, String secret) {
        if (secret == null || secret.isEmpty()) {
            return webhook;
        }

        try {
            long timestamp = System.currentTimeMillis();
            String stringToSign = timestamp + "\n" + secret;

            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes("UTF-8"), "HmacSHA256"));
            byte[] signData = mac.doFinal(stringToSign.getBytes("UTF-8"));
            String sign =
                    java.net.URLEncoder.encode(
                            java.util.Base64.getEncoder().encodeToString(signData), "UTF-8");

            return webhook + "&timestamp=" + timestamp + "&sign=" + sign;
        } catch (Exception e) {
            log.error("钉钉签名失败", e);
            return webhook;
        }
    }

    /** 构建钉钉消息体 */
    private Map<String, Object> buildDingtalkMessage(String title, String content) {
        Map<String, Object> markdown = new HashMap<>();
        markdown.put("title", title);
        markdown.put("text", content);

        Map<String, Object> message = new HashMap<>();
        message.put("msgtype", "markdown");
        message.put("markdown", markdown);

        return message;
    }
}
