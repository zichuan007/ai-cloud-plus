package com.ai.cloud.common.idempotent.interceptor;

import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.TreeMap;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import com.fasterxml.jackson.databind.ObjectMapper;

import com.ai.cloud.common.core.response.EnhancedResult;
import com.ai.cloud.common.idempotent.annotation.Idempotent;
import com.ai.cloud.common.security.util.UserContextHolder;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 幂等性拦截器 防止接口重复提交
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-12
 */
@Slf4j
@RequiredArgsConstructor
public class IdempotentInterceptor implements HandlerInterceptor {

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    @Override
    public boolean preHandle(
            HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {

        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        HandlerMethod handlerMethod = (HandlerMethod) handler;
        Method method = handlerMethod.getMethod();

        // 检查方法上是否有 @Idempotent 注解
        Idempotent idempotent = method.getAnnotation(Idempotent.class);
        if (idempotent == null) {
            return true;
        }

        // 生成幂等键
        String idempotentKey = generateIdempotentKey(request, idempotent);

        // 尝试设置 Redis key（如果已存在则返回 false）
        Boolean success =
                redisTemplate
                        .opsForValue()
                        .setIfAbsent(
                                idempotentKey,
                                "1",
                                idempotent.expire(),
                                java.util.concurrent.TimeUnit.SECONDS);

        if (Boolean.FALSE.equals(success)) {
            // 幂等键已存在，说明是重复提交
            log.warn("重复提交拦截: key={}, uri={}", idempotentKey, request.getRequestURI());

            response.setContentType("application/json;charset=UTF-8");
            response.setStatus(429); // Too Many Requests
            response.getWriter()
                    .write(
                            objectMapper.writeValueAsString(
                                    EnhancedResult.error(429, idempotent.message())));
            return false;
        }

        return true;
    }

    /** 生成幂等键 */
    private String generateIdempotentKey(HttpServletRequest request, Idempotent idempotent) {
        StringBuilder keyBuilder = new StringBuilder(idempotent.prefix());

        switch (idempotent.strategy()) {
            case TOKEN:
                // 从请求头获取 Token
                String token = request.getHeader("X-Idempotent-Token");
                if (token == null || token.isEmpty()) {
                    token = request.getParameter("idempotentToken");
                }
                keyBuilder.append(token != null ? token : "no-token");
                break;

            case PARAM_MD5:
                // 基于请求参数 MD5
                String params = getRequestParams(request);
                keyBuilder.append(md5(params));
                break;

            case USER_PATH:
                // 基于用户 ID + 接口路径
                Long userId = UserContextHolder.getCurrentUserId();
                keyBuilder
                        .append(userId != null ? userId : "anonymous")
                        .append(":")
                        .append(request.getRequestURI());
                break;

            default:
                keyBuilder.append("default");
                break;
        }

        return keyBuilder.toString();
    }

    /** 获取请求参数（按 key 排序保证稳定性） */
    private String getRequestParams(HttpServletRequest request) {
        StringBuilder params = new StringBuilder();
        new TreeMap<>(request.getParameterMap())
                .forEach(
                        (key, values) -> {
                            params.append(key)
                                    .append("=")
                                    .append(Arrays.toString(values))
                                    .append("&");
                        });
        return params.toString();
    }

    /** MD5 加密 */
    private String md5(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] messageDigest = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : messageDigest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            log.error("MD5 加密失败", e);
            return input;
        }
    }
}
