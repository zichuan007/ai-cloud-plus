package com.ai.cloud.common.security.interceptor;

import java.io.BufferedReader;
import java.io.IOException;
import java.security.MessageDigest;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import com.fasterxml.jackson.databind.ObjectMapper;

import com.ai.cloud.common.core.response.EnhancedResult;
import com.ai.cloud.common.security.annotation.ApiSignature;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * API 签名验证拦截器 验证请求头中的 timestamp, nonce, sign 参数
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-12
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ApiSignatureInterceptor implements HandlerInterceptor {

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    /** 签名 Header 常量 */
    private static final String HEADER_TIMESTAMP = "X-Timestamp";

    private static final String HEADER_NONCE = "X-Nonce";
    private static final String HEADER_SIGN = "X-Sign";
    private static final String HEADER_APP_ID = "X-App-Id";

    /** Redis Key 前缀 */
    private static final String NONCE_KEY_PREFIX = "api:nonce:";

    @Override
    public boolean preHandle(
            HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        HandlerMethod handlerMethod = (HandlerMethod) handler;
        ApiSignature signature = handlerMethod.getMethodAnnotation(ApiSignature.class);

        if (signature == null) {
            return true;
        }

        // 1. 获取签名参数
        String appId = request.getHeader(HEADER_APP_ID);
        String timestamp = request.getHeader(HEADER_TIMESTAMP);
        String nonce = request.getHeader(HEADER_NONCE);
        String sign = request.getHeader(HEADER_SIGN);

        if (appId == null || timestamp == null || nonce == null || sign == null) {
            return sendError(response, 401, "缺少签名参数");
        }

        // 2. 验证时间戳 (防重放)
        long now = System.currentTimeMillis() / 1000;
        long reqTime = Long.parseLong(timestamp);
        if (Math.abs(now - reqTime) > signature.expire()) {
            return sendError(response, 401, "请求已过期");
        }

        // 3. 验证 Nonce (防重放)
        String nonceKey = NONCE_KEY_PREFIX + appId + ":" + nonce;
        Boolean isFirst =
                redisTemplate
                        .opsForValue()
                        .setIfAbsent(
                                nonceKey,
                                "1",
                                signature.expire(),
                                java.util.concurrent.TimeUnit.SECONDS);
        if (Boolean.FALSE.equals(isFirst)) {
            return sendError(response, 401, "重复请求");
        }

        // 4. 验证签名
        String body = "";
        if (signature.checkBody()) {
            body = getRequestBody(request);
        }

        // 这里简化处理，实际应从数据库或配置中心获取 AppSecret
        String appSecret = getSecretByAppId(appId);
        if (appSecret == null) {
            return sendError(response, 401, "无效的 AppId");
        }

        String expectedSign = generateSign(appSecret, timestamp, nonce, body);
        if (!expectedSign.equalsIgnoreCase(sign)) {
            log.warn("签名验证失败: appId={}, expected={}, actual={}", appId, expectedSign, sign);
            return sendError(response, 401, "签名验证失败");
        }

        return true;
    }

    /** 获取请求体 */
    private String getRequestBody(HttpServletRequest request) throws IOException {
        BufferedReader reader = request.getReader();
        StringBuilder sb = new StringBuilder();
        char[] buf = new char[1024];
        int rd;
        while ((rd = reader.read(buf)) != -1) {
            sb.append(buf, 0, rd);
        }
        return sb.toString();
    }

    /** 生成签名 规则：MD5(appSecret + timestamp + nonce + body) */
    private String generateSign(String appSecret, String timestamp, String nonce, String body) {
        String content = appSecret + timestamp + nonce + body;
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(content.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException("签名生成失败", e);
        }
    }

    /** 模拟获取 AppSecret TODO: 实际应从数据库或 Nacos 配置中获取 */
    private String getSecretByAppId(String appId) {
        // 示例：固定密钥
        if ("test-app".equals(appId)) {
            return "test-secret-key-123456";
        }
        return null;
    }

    /** 返回错误响应 */
    private boolean sendError(HttpServletResponse response, int code, String message)
            throws Exception {
        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(code);
        response.getWriter()
                .write(objectMapper.writeValueAsString(EnhancedResult.error(code, message)));
        return false;
    }
}
