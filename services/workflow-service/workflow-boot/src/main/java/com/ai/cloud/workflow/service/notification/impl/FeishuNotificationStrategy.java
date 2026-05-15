package com.ai.cloud.workflow.service.notification.impl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpHeaders;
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
 * 飞书通知渠道实现。 支持通过飞书开放平台 API 发送消息。 优化点： 1. 使用 FastJSON2 解析响应 2. 添加 Token 缓存机制 3. 完善错误码处理 4. 添加重试机制 5.
 * 配置全链路数据库化
 *
 * @author libin
 * @version V3.0
 * @since 2026-04-20
 */
@Component
@Slf4j
public class FeishuNotificationStrategy implements NotificationChannel {

    private final TokenCacheManager tokenCacheManager;
    private final WebClient webClient;

    /** 飞书 API 基础地址 */
    private static final String FEISHU_API_BASE = "https://open.feishu.cn/open-apis";

    /** Token 缓存键前缀 */
    private static final String TOKEN_CACHE_PREFIX = "feishu:token:";

    /** 最大重试次数 */
    private static final int MAX_RETRY_COUNT = 2;

    public FeishuNotificationStrategy(
            TokenCacheManager tokenCacheManager, WebClient.Builder webClientBuilder) {
        this.tokenCacheManager = tokenCacheManager;
        this.webClient = webClientBuilder.build();
    }

    @Override
    public String getChannelCode() {
        return "feishu";
    }

    @Override
    public NotificationResult send(
            String receiverId, String title, String content, Map<String, Object> config) {
        try {
            // 1. 获取配置（强制从传入的 config 中获取，该参数由 DispatchService 从数据库注入）
            String appId = (String) config.get("app_id");
            String appSecret = (String) config.get("app_secret");

            if (appId == null || appSecret == null) {
                return NotificationResult.failure(
                        "飞书 App ID 或 Secret 未配置（请检查数据库 wf_notify_channel/sys_notify_channel 表）");
            }

            // 2. 获取 tenant_access_token（带缓存）
            String token = getTenantAccessToken(appId, appSecret);
            if (token == null) {
                return NotificationResult.failure("获取飞书 Token 失败");
            }

            // 3. 发送消息（带重试，传入 config 以支持链接）
            return sendMessageWithRetry(receiverId, title, content, token, appId, config);
        } catch (Exception e) {
            log.error("飞书通知发送异常: receiverId={}", receiverId, e);
            return NotificationResult.failure("飞书通知发送异常: " + e.getMessage());
        }
    }

    @Override
    public boolean validateConfig(Map<String, Object> config) {
        return config.containsKey("app_id") && config.containsKey("app_secret");
    }

    /**
     * 获取 tenant_access_token（带缓存机制）。
     *
     * @param appId 应用 ID
     * @param appSecret 应用密钥
     * @return tenant_access_token，失败返回 null
     */
    private String getTenantAccessToken(String appId, String appSecret) {
        String cacheKey = TOKEN_CACHE_PREFIX + appId;

        // 1. 检查缓存
        String cachedToken = tokenCacheManager.getToken(cacheKey);
        if (cachedToken != null) {
            log.debug("使用缓存的飞书 Token: appId={}", appId);
            return cachedToken;
        }

        // 2. 请求新 Token
        try {
            Map<String, String> body = new HashMap<>();
            body.put("app_id", appId);
            body.put("app_secret", appSecret);

            String response =
                    webClient
                            .post()
                            .uri(FEISHU_API_BASE + "/auth/v3/tenant_access_token/internal")
                            .contentType(MediaType.APPLICATION_JSON)
                            .bodyValue(body)
                            .retrieve()
                            .bodyToMono(String.class)
                            .block();

            if (response == null) {
                log.error("获取飞书 Token 失败：响应为空");
                return null;
            }

            // 3. 使用 FastJSON2 解析响应
            JSONObject json = JSON.parseObject(response);
            int code = json.getIntValue("code");

            if (code != 0) {
                String errorMsg = json.getString("msg");
                log.error("获取飞书 Token 失败: code={}, msg={}", code, errorMsg);
                return null;
            }

            String token = json.getString("tenant_access_token");
            long expire = json.getLongValue("expire");

            if (token == null || token.isEmpty()) {
                log.error("获取飞书 Token 失败：token 为空");
                return null;
            }

            // 4. 缓存 Token
            tokenCacheManager.putToken(cacheKey, token, expire);
            log.info("飞书 Token 获取成功并缓存: appId={}, expire={}s", appId, expire);

            return token;
        } catch (Exception e) {
            log.error("获取飞书 Token 异常: appId={}", appId, e);
            return null;
        }
    }

    /**
     * 发送消息（带重试机制）。
     *
     * @param receiverId 接收人 ID
     * @param title 消息标题
     * @param content 消息内容
     * @param token 访问令牌
     * @param config 配置信息（包含链接等）
     * @return 发送结果
     */
    private NotificationResult sendMessageWithRetry(
            String receiverId,
            String title,
            String content,
            String token,
            String appId,
            Map<String, Object> config) {
        Exception lastException = null;

        for (int attempt = 1; attempt <= MAX_RETRY_COUNT; attempt++) {
            try {
                String response =
                        webClient
                                .post()
                                .uri(FEISHU_API_BASE + "/im/v1/messages?receive_id_type=open_id")
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON)
                                .bodyValue(buildFeishuMessage(receiverId, title, content, config))
                                .retrieve()
                                .bodyToMono(String.class)
                                .block();

                if (response == null) {
                    log.warn("飞书消息发送响应为空，尝试重试: attempt={}", attempt);
                    continue;
                }

                // 使用 FastJSON2 解析响应
                JSONObject json = JSON.parseObject(response);
                int code = json.getIntValue("code");

                if (code == 0) {
                    log.info("飞书通知发送成功: receiverId={}", receiverId);
                    return NotificationResult.success(response);
                }

                // Token 过期，刷新后重试
                if (code == 99991663 || code == 99991664) {
                    log.warn("飞书 Token 已过期，清除缓存并重试: attempt={}", attempt);
                    tokenCacheManager.removeToken(TOKEN_CACHE_PREFIX + appId);
                    continue;
                }

                String errorMsg = json.getString("msg");
                log.error("飞书消息发送失败: code={}, msg={}", code, errorMsg);
                return NotificationResult.failure("飞书消息发送失败: " + errorMsg);

            } catch (Exception e) {
                lastException = e;
                log.warn("飞书消息发送异常，尝试重试: attempt={}, error={}", attempt, e.getMessage());

                if (attempt < MAX_RETRY_COUNT) {
                    try {
                        Thread.sleep(1000L * attempt); // 指数退避
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
        }

        if (lastException != null) {
            return NotificationResult.failure(
                    "飞书消息发送失败，已重试 " + MAX_RETRY_COUNT + " 次: " + lastException.getMessage());
        }
        return NotificationResult.failure("飞书消息发送失败");
    }

    /**
     * 构建飞书消息体（支持卡片和按钮）。
     *
     * @param receiverId 接收人 ID
     * @param title 消息标题
     * @param content 消息内容
     * @param config 配置信息
     * @return 飞书消息体
     */
    private Map<String, Object> buildFeishuMessage(
            String receiverId, String title, String content, Map<String, Object> config) {

        // 1. 构建 Header
        Map<String, Object> titleObj = new HashMap<>();
        titleObj.put("tag", "plain_text");
        titleObj.put("content", title);

        Map<String, Object> header = new HashMap<>();
        header.put("title", titleObj);
        header.put("template", "blue"); // 蓝色主题

        // 2. 构建 Elements
        List<Map<String, Object>> elements = new ArrayList<>();

        // 2.1 内容文本 (Markdown)
        Map<String, Object> textObj = new HashMap<>();
        textObj.put("tag", "lark_md");
        textObj.put("content", content);

        Map<String, Object> divElement = new HashMap<>();
        divElement.put("tag", "div");
        divElement.put("text", textObj);
        elements.add(divElement);

        // 2.2 按钮 (如果有链接)
        String url = (String) config.get("url");
        if (url != null && !url.isEmpty()) {
            Map<String, Object> btnText = new HashMap<>();
            btnText.put("tag", "plain_text");
            btnText.put("content", "👉 点击前往处理");

            Map<String, Object> button = new HashMap<>();
            button.put("tag", "button");
            button.put("text", btnText);
            button.put("type", "primary"); // 蓝色按钮
            button.put("url", url);
            button.put(
                    "multi_url",
                    new HashMap<String, String>() {
                        {
                            put("url", url); // 移动端
                            put("pc_url", url); // PC 端
                        }
                    });

            Map<String, Object> actionElement = new HashMap<>();
            actionElement.put("tag", "action");
            actionElement.put("actions", Collections.singletonList(button));
            elements.add(actionElement);

            log.debug("飞书发送 ActionCard 消息，URL: {}", url);
        } else {
            log.debug("飞书发送普通卡片消息 (无链接)");
        }

        // 3. 组装卡片
        Map<String, Object> card = new HashMap<>();
        card.put(
                "config",
                new HashMap<String, Object>() {
                    {
                        put("wide_screen_mode", true);
                    }
                });
        card.put("header", header);
        card.put("elements", elements);

        // 4. 最终消息体
        Map<String, Object> message = new HashMap<>();
        message.put("receive_id", receiverId);
        message.put("msg_type", "interactive");
        message.put("content", JSON.toJSONString(card));

        return message;
    }
}
