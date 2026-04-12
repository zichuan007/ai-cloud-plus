package com.ai.cloud.workflow.service.notification.impl;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import com.ai.cloud.workflow.service.notification.NotificationChannel;
import com.ai.cloud.workflow.service.notification.NotificationResult;

/**
 * 企业微信通知渠道实现 支持通过企业微信应用消息 API 发送通知
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-11
 */
@Component
public class WechatWorkNotificationStrategy implements NotificationChannel {

    private static final Logger log = LoggerFactory.getLogger(WechatWorkNotificationStrategy.class);
    private final WebClient webClient = WebClient.create();

    @Override
    public String getChannelCode() {
        return "wechat_work";
    }

    @Override
    public NotificationResult send(
            String receiverId, String title, String content, Map<String, Object> config) {
        try {
            String corpId = (String) config.get("corp_id");
            String corpSecret = (String) config.get("corp_secret");
            String agentId = (String) config.get("agent_id");

            if (corpId == null || corpSecret == null || agentId == null) {
                return NotificationResult.failure("企业微信配置不完整");
            }

            String token = getAccessToken(corpId, corpSecret);
            if (token == null) {
                return NotificationResult.failure("获取企业微信 Token 失败");
            }

            String response =
                    webClient
                            .post()
                            .uri(
                                    "https://qyapi.weixin.qq.com/cgi-bin/message/send?access_token="
                                            + token)
                            .contentType(MediaType.APPLICATION_JSON)
                            .bodyValue(buildWechatMessage(receiverId, agentId, title, content))
                            .retrieve()
                            .bodyToMono(String.class)
                            .block();

            log.info("企业微信通知发送成功: receiver={}", receiverId);
            return NotificationResult.success(response);
        } catch (Exception e) {
            log.error("企业微信通知发送失败", e);
            return NotificationResult.failure(e.getMessage());
        }
    }

    @Override
    public boolean validateConfig(Map<String, Object> config) {
        return config.containsKey("corp_id")
                && config.containsKey("corp_secret")
                && config.containsKey("agent_id");
    }

    /** 获取企业微信 Access Token */
    private String getAccessToken(String corpId, String corpSecret) {
        try {
            String response =
                    webClient
                            .get()
                            .uri(
                                    "https://qyapi.weixin.qq.com/cgi-bin/gettoken?corpid="
                                            + corpId
                                            + "&corpsecret="
                                            + corpSecret)
                            .retrieve()
                            .bodyToMono(String.class)
                            .block();

            if (response != null && response.contains("access_token")) {
                int start = response.indexOf("\"access_token\":\"") + 16;
                int end = response.indexOf("\"", start);
                return response.substring(start, end);
            }
            return null;
        } catch (Exception e) {
            log.error("获取企业微信 Token 失败", e);
            return null;
        }
    }

    /** 构建企业微信消息体 */
    private Map<String, Object> buildWechatMessage(
            String userId, String agentId, String title, String content) {
        return Map.of(
                "touser",
                userId,
                "msgtype",
                "textcard",
                "agentid",
                agentId,
                "textcard",
                Map.of(
                        "title",
                        title,
                        "description",
                        content,
                        "url",
                        "https://example.com",
                        "btntxt",
                        "查看详情"));
    }
}
