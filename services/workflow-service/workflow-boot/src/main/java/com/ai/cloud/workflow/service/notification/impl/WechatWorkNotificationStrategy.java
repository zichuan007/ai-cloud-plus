package com.ai.cloud.workflow.service.notification.impl;

import java.util.HashMap;
import java.util.Map;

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
 * 企业微信通知渠道实现。 支持通过企业微信应用消息 API 发送通知。 优化点： 1. 使用 FastJSON2 解析响应 2. 添加 Token 缓存机制 3. 完善错误码处理 4.
 * 添加重试机制
 *
 * @author libin
 * @version V2.0
 * @since 2026-04-11
 */
@Component
@Slf4j
public class WechatWorkNotificationStrategy implements NotificationChannel {

    private final WebClient webClient;
    private final TokenCacheManager tokenCacheManager;

    /** 企业微信 API 基础地址 */
    private static final String WECHAT_API_BASE = "https://qyapi.weixin.qq.com/cgi-bin";

    /** Token 缓存键前缀 */
    private static final String TOKEN_CACHE_PREFIX = "wechat:token:";

    /** 最大重试次数 */
    private static final int MAX_RETRY_COUNT = 2;

    public WechatWorkNotificationStrategy(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.build();
        this.tokenCacheManager = new TokenCacheManager();
    }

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
                return NotificationResult.failure("企业微信配置不完整（需要 corp_id, corp_secret, agent_id）");
            }

            // 1. 获取 Access Token（带缓存）
            String token = getAccessToken(corpId, corpSecret);
            if (token == null) {
                return NotificationResult.failure("获取企业微信 Token 失败");
            }

            // 2. 发送消息（带重试）
            return sendMessageWithRetry(receiverId, agentId, title, content, token);
        } catch (Exception e) {
            log.error("企业微信通知发送异常: receiverId={}", receiverId, e);
            return NotificationResult.failure("企业微信通知发送异常: " + e.getMessage());
        }
    }

    @Override
    public boolean validateConfig(Map<String, Object> config) {
        return config.containsKey("corp_id")
                && config.containsKey("corp_secret")
                && config.containsKey("agent_id");
    }

    /**
     * 获取企业微信 Access Token（带缓存机制）。
     *
     * @param corpId 企业 ID
     * @param corpSecret 应用密钥
     * @return access_token，失败返回 null
     */
    private String getAccessToken(String corpId, String corpSecret) {
        String cacheKey = TOKEN_CACHE_PREFIX + corpId;

        // 1. 检查缓存
        String cachedToken = tokenCacheManager.getToken(cacheKey);
        if (cachedToken != null) {
            log.debug("使用缓存的企业微信 Token: corpId={}", corpId);
            return cachedToken;
        }

        // 2. 请求新 Token
        try {
            String response =
                    webClient
                            .get()
                            .uri(
                                    WECHAT_API_BASE
                                            + "/gettoken?corpid={corpId}&corpsecret={corpSecret}",
                                    corpId,
                                    corpSecret)
                            .retrieve()
                            .bodyToMono(String.class)
                            .block();

            if (response == null) {
                log.error("获取企业微信 Token 失败：响应为空");
                return null;
            }

            // 3. 使用 FastJSON2 解析响应
            JSONObject json = JSON.parseObject(response);
            int errcode = json.getIntValue("errcode");

            if (errcode != 0) {
                String errmsg = json.getString("errmsg");
                log.error("获取企业微信 Token 失败: errcode={}, errmsg={}", errcode, errmsg);
                return null;
            }

            String token = json.getString("access_token");
            long expiresIn = json.getLongValue("expires_in");

            if (token == null || token.isEmpty()) {
                log.error("获取企业微信 Token 失败：token 为空");
                return null;
            }

            // 4. 缓存 Token
            tokenCacheManager.putToken(cacheKey, token, expiresIn);
            log.info("企业微信 Token 获取成功并缓存: corpId={}, expiresIn={}s", corpId, expiresIn);

            return token;
        } catch (Exception e) {
            log.error("获取企业微信 Token 异常: corpId={}", corpId, e);
            return null;
        }
    }

    /**
     * 发送消息（带重试机制）。
     *
     * @param userId 用户 ID
     * @param agentId 应用 ID
     * @param title 消息标题
     * @param content 消息内容
     * @param token 访问令牌
     * @return 发送结果
     */
    private NotificationResult sendMessageWithRetry(
            String userId, String agentId, String title, String content, String token) {
        Exception lastException = null;

        for (int attempt = 1; attempt <= MAX_RETRY_COUNT; attempt++) {
            try {
                String response =
                        webClient
                                .post()
                                .uri(WECHAT_API_BASE + "/message/send?access_token={token}", token)
                                .contentType(MediaType.APPLICATION_JSON)
                                .bodyValue(buildWechatMessage(userId, agentId, title, content))
                                .retrieve()
                                .bodyToMono(String.class)
                                .block();

                if (response == null) {
                    log.warn("企业微信消息发送响应为空，尝试重试: attempt={}", attempt);
                    continue;
                }

                // 使用 FastJSON2 解析响应
                JSONObject json = JSON.parseObject(response);
                int errcode = json.getIntValue("errcode");

                if (errcode == 0) {
                    log.info("企业微信通知发送成功: userId={}, agentId={}", userId, agentId);
                    return NotificationResult.success(response);
                }

                // Token 过期或无效，刷新后重试
                if (errcode == 42001 || errcode == 40014 || errcode == 40001) {
                    log.warn("企业微信 Token 已过期或无效，清除缓存并重试: attempt={}, errcode={}", attempt, errcode);
                    String cacheKey = TOKEN_CACHE_PREFIX + userId;
                    tokenCacheManager.removeToken(cacheKey);
                    continue;
                }

                String errmsg = json.getString("errmsg");
                log.error("企业微信消息发送失败: errcode={}, errmsg={}", errcode, errmsg);
                return NotificationResult.failure("企业微信消息发送失败: " + errmsg);

            } catch (Exception e) {
                lastException = e;
                log.warn("企业微信消息发送异常，尝试重试: attempt={}, error={}", attempt, e.getMessage());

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
                    "企业微信消息发送失败，已重试 " + MAX_RETRY_COUNT + " 次: " + lastException.getMessage());
        }
        return NotificationResult.failure("企业微信消息发送失败");
    }

    /**
     * 构建企业微信消息体（文本卡片消息）。
     *
     * @param userId 用户 ID
     * @param agentId 应用 ID
     * @param title 消息标题
     * @param content 消息内容
     * @return 企业微信消息体
     */
    private Map<String, Object> buildWechatMessage(
            String userId, String agentId, String title, String content) {
        Map<String, Object> textCard = new HashMap<>();
        textCard.put("title", title);
        textCard.put("description", content);
        textCard.put("url", "https://example.com"); // 可配置
        textCard.put("btntxt", "查看详情");

        Map<String, Object> message = new HashMap<>();
        message.put("touser", userId);
        message.put("msgtype", "textcard");
        message.put("agentid", agentId);
        message.put("textcard", textCard);

        return message;
    }
}
