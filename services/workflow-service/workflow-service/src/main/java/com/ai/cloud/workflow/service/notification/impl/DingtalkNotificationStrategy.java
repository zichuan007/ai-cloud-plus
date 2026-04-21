package com.ai.cloud.workflow.service.notification.impl;

import java.util.HashMap;
import java.util.Map;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;

import com.ai.cloud.workflow.service.notification.NotificationChannel;
import com.ai.cloud.workflow.service.notification.NotificationResult;
import com.ai.cloud.workflow.service.notification.TokenCacheManager;

import lombok.extern.slf4j.Slf4j;

/**
 * 钉钉通知渠道实现。 支持两种模式： 1. 企业内部应用模式 (AppKey/AppSecret) - 推荐，支持发送给具体用户 2. 群机器人 Webhook 模式
 * (Webhook/Secret) - 仅支持发送到群
 *
 * @author libin
 * @version V3.0
 * @since 2026-04-20
 */
@Component
@Slf4j
public class DingtalkNotificationStrategy implements NotificationChannel {

    private final WebClient webClient;
    private final TokenCacheManager tokenCacheManager;

    /** 钉钉 API 基础地址 */
    private static final String DINGTALK_API_BASE = "https://oapi.dingtalk.com";

    /** Token 缓存键前缀 */
    private static final String TOKEN_CACHE_PREFIX = "dingtalk:token:";

    /** 最大重试次数 */
    private static final int MAX_RETRY_COUNT = 2;

    public DingtalkNotificationStrategy(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.build();
        this.tokenCacheManager = new TokenCacheManager();
    }

    @Override
    public String getChannelCode() {
        return "dingtalk";
    }

    @Override
    public NotificationResult send(
            String receiverId, String title, String content, Map<String, Object> config) {
        try {
            // 1. 检查配置模式
            String appKey = (String) config.get("app_key");
            String appSecret = (String) config.get("app_secret");
            String webhook = (String) config.get("webhook");

            // 优先使用应用模式 (AppKey/AppSecret)
            if (appKey != null && appSecret != null) {
                return sendViaAppMode(receiverId, title, content, config, appKey, appSecret);
            }

            // 降级使用 Webhook 模式
            if (webhook != null) {
                return sendViaWebhookMode(receiverId, title, content, config);
            }

            return NotificationResult.failure("钉钉配置不完整：请配置 AppKey/AppSecret 或 Webhook");

        } catch (Exception e) {
            log.error("钉钉通知发送异常: receiverId={}", receiverId, e);
            return NotificationResult.failure("钉钉通知发送异常: " + e.getMessage());
        }
    }

    /** 应用模式发送 (支持发送给个人) */
    private NotificationResult sendViaAppMode(
            String userId,
            String title,
            String content,
            Map<String, Object> config,
            String appKey,
            String appSecret) {
        try {
            // 1. 获取 Token
            String token = getAccessToken(appKey, appSecret);
            if (token == null) {
                return NotificationResult.failure("获取钉钉 Token 失败");
            }

            // 2. 发送工作通知 (传入 config 以支持卡片链接)
            return sendWorkNotification(userId, title, content, token, config);
        } catch (Exception e) {
            log.error("钉钉应用模式发送失败", e);
            return NotificationResult.failure(e.getMessage());
        }
    }

    /** Webhook 模式发送 (发送到群) */
    private NotificationResult sendViaWebhookMode(
            String receiverId, String title, String content, Map<String, Object> config) {
        String webhook = (String) config.get("webhook");
        String secret = (String) config.get("secret");

        try {
            String signedUrl = signWebhook(webhook, secret);
            String response =
                    webClient
                            .post()
                            .uri(signedUrl)
                            .contentType(MediaType.APPLICATION_JSON)
                            .bodyValue(buildWebhookMessage(title, content))
                            .retrieve()
                            .bodyToMono(String.class)
                            .block();

            if (response == null) return NotificationResult.failure("响应为空");

            JSONObject json = JSON.parseObject(response);
            if (json.getIntValue("errcode") == 0) {
                return NotificationResult.success(response);
            }
            return NotificationResult.failure("Webhook 发送失败: " + json.getString("errmsg"));
        } catch (Exception e) {
            return NotificationResult.failure("Webhook 发送异常: " + e.getMessage());
        }
    }

    private String getAccessToken(String appKey, String appSecret) {
        String cacheKey = TOKEN_CACHE_PREFIX + appKey;
        String cachedToken = tokenCacheManager.getToken(cacheKey);
        if (cachedToken != null) return cachedToken;

        try {
            String response =
                    webClient
                            .get()
                            .uri(
                                    DINGTALK_API_BASE
                                            + "/gettoken?appkey={appKey}&appsecret={appSecret}",
                                    appKey,
                                    appSecret)
                            .retrieve()
                            .bodyToMono(String.class)
                            .block();

            if (response == null) return null;

            JSONObject json = JSON.parseObject(response);
            if (json.getIntValue("errcode") == 0) {
                String token = json.getString("access_token");
                long expiresIn = json.getLongValue("expires_in");
                tokenCacheManager.putToken(cacheKey, token, expiresIn);
                return token;
            }
            log.error("获取钉钉 Token 失败: {}", json.getString("errmsg"));
            return null;
        } catch (Exception e) {
            log.error("获取钉钉 Token 异常", e);
            return null;
        }
    }

    private NotificationResult sendWorkNotification(
            String userId, String title, String content, String token, Map<String, Object> config) {
        try {
            Map<String, Object> msg = new HashMap<>();

            // 检查是否配置了链接，如果有则发送 ActionCard 卡片消息
            String url = (String) config.get("url");
            String pcUrl = (String) config.get("pc_url"); // 钉钉支持 PC 端跳转链接

            if (url != null && !url.isEmpty()) {
                // 构建 ActionCard 消息
                msg.put("msgtype", "action_card");
                Map<String, Object> actionCard = new HashMap<>();
                actionCard.put("title", title);
                actionCard.put("markdown", content); // 支持 Markdown
                actionCard.put("single_title", "👉 点击前往处理");
                actionCard.put("single_url", url);
                if (pcUrl != null && !pcUrl.isEmpty()) {
                    actionCard.put("pc_action_card", true); // 开启 PC 端卡片
                    actionCard.put("pc_single_url", pcUrl);
                }
                msg.put("action_card", actionCard);
                log.debug("钉钉发送 ActionCard 消息，URL: {}", url);
            } else {
                // 降级为纯文本消息
                msg.put("msgtype", "text");
                Map<String, Object> text = new HashMap<>();
                text.put("content", title + "\n" + content);
                msg.put("text", text);
                log.debug("钉钉发送 Text 消息 (无链接)");
            }

            Map<String, Object> body = new HashMap<>();
            body.put("agent_id", 0); // 默认 0，如果有具体 AgentId 可配置
            body.put("userid_list", userId);
            body.put("msg", msg);

            String response =
                    webClient
                            .post()
                            .uri(
                                    DINGTALK_API_BASE
                                            + "/topapi/message/corpconversation/asyncsend_v2?access_token={token}",
                                    token)
                            .contentType(MediaType.APPLICATION_JSON)
                            .bodyValue(body)
                            .retrieve()
                            .bodyToMono(String.class)
                            .block();

            if (response == null) return NotificationResult.failure("响应为空");

            JSONObject json = JSON.parseObject(response);
            if (json.getIntValue("errcode") == 0) {
                log.info("钉钉工作通知发送成功: userId={}, hasUrl={}", userId, url != null);
                return NotificationResult.success(response);
            }
            return NotificationResult.failure("发送失败: " + json.getString("errmsg"));
        } catch (Exception e) {
            return NotificationResult.failure("发送异常: " + e.getMessage());
        }
    }

    private String signWebhook(String webhook, String secret) {
        if (secret == null || secret.isEmpty()) return webhook;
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
            return webhook;
        }
    }

    private Map<String, Object> buildWebhookMessage(String title, String content) {
        Map<String, Object> markdown = new HashMap<>();
        markdown.put("title", title);
        markdown.put("text", content);
        Map<String, Object> msg = new HashMap<>();
        msg.put("msgtype", "markdown");
        msg.put("markdown", markdown);
        return msg;
    }

    @Override
    public boolean validateConfig(Map<String, Object> config) {
        boolean hasAppMode = config.containsKey("app_key") && config.containsKey("app_secret");
        boolean hasWebhook = config.containsKey("webhook");
        return hasAppMode || hasWebhook;
    }
}
