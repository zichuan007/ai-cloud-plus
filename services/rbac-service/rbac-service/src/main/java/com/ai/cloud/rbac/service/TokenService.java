package com.ai.cloud.rbac.service;

import java.time.Duration;
import java.util.Set;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.ai.cloud.common.core.exception.BusinessException;
import com.ai.cloud.common.security.exception.TokenAuthenticationException;
import com.ai.cloud.common.security.util.JwtUtil;
import com.ai.cloud.rbac.common.CacheConstants;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 令牌生命周期管理服务 负责 Access Token 和 Refresh Token 的签发、轮转、校验与吊销
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-12
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TokenService {

    private final JwtUtil jwtUtil;
    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper objectMapper;

    /** 绝对最大有效期：30 天 */
    private static final long ABSOLUTE_MAX_AGE_MS = 30L * 24 * 60 * 60 * 1000;

    /** 滑动窗口有效期：7 天 */
    private static final long SLIDING_WINDOW_MS = 7L * 24 * 60 * 60 * 1000;

    /**
     * 刷新令牌 (核心逻辑：轮转 + 绝对上限校验)
     *
     * @param oldRefreshToken 旧刷新令牌
     * @param deviceFingerprint 设备指纹
     * @return 新的令牌对
     */
    public TokenPair refresh(String oldRefreshToken, String deviceFingerprint) {
        if (!StringUtils.hasText(oldRefreshToken)) {
            throw new TokenAuthenticationException("Refresh Token 不能为空");
        }

        String redisKey = CacheConstants.REFRESH_TOKEN_KEY + oldRefreshToken;
        String json = stringRedisTemplate.opsForValue().get(redisKey);

        // 1. 基础存在性校验 (若不存在，可能是已过期或已被轮转)
        if (json == null) {
            log.warn("刷新令牌无效或已被轮转: {}", oldRefreshToken);
            throw new TokenAuthenticationException("登录态已失效，请重新登录");
        }

        RefreshTokenMeta meta;
        try {
            meta = objectMapper.readValue(json, RefreshTokenMeta.class);
        } catch (JsonProcessingException e) {
            log.error("解析 Refresh Token 元数据失败", e);
            throw new TokenAuthenticationException("令牌数据损坏");
        }

        // 2. 绝对上限校验 (防无限续期)
        long now = System.currentTimeMillis();
        if (now - meta.getIssuedAt() > ABSOLUTE_MAX_AGE_MS) {
            stringRedisTemplate.delete(redisKey);
            throw new TokenAuthenticationException("登录态已过期 (超过 30 天)，请重新登录");
        }

        // 3. 设备指纹校验 (防跨环境盗用)
        if (!deviceFingerprint.equals(meta.getDeviceFingerprint())) {
            log.error("设备指纹不匹配! 预期: {}, 实际: {}", meta.getDeviceFingerprint(), deviceFingerprint);
            // 安全熔断：检测到盗用，吊销该用户所有会话
            revokeAllUserSessions(meta.getUserId());
            throw new TokenAuthenticationException("检测到异常设备访问，已强制下线");
        }

        // 4. 令牌轮转 (Token Rotation)
        // 生成新 Refresh Token
        String newRefreshToken = java.util.UUID.randomUUID().toString().replace("-", "");
        meta.setLastActive(now);

        String newRedisKey = CacheConstants.REFRESH_TOKEN_KEY + newRefreshToken;
        try {
            String newJson = objectMapper.writeValueAsString(meta);
            // 原子写入新 Token (重置 7 天滑动窗口)
            stringRedisTemplate
                    .opsForValue()
                    .set(newRedisKey, newJson, Duration.ofMillis(SLIDING_WINDOW_MS));

            // 删除旧 Token (若并发刷新，旧 Token 可能已被其他请求删除，此处 delete 是安全的)
            stringRedisTemplate.delete(redisKey);
        } catch (JsonProcessingException e) {
            log.error("序列化新 Refresh Token 元数据失败", e);
            throw new BusinessException("令牌刷新失败");
        }

        // 5. 签发新 Access Token
        String newAccessToken =
                jwtUtil.generateTokenWithClaims(String.valueOf(meta.getUserId()), meta.getUserId());

        log.info(
                "令牌刷新成功: userId={}, rotated={}",
                meta.getUserId(),
                oldRefreshToken.substring(0, 8) + "...");
        return new TokenPair(newAccessToken, newRefreshToken);
    }

    /** 存储 Refresh Token (登录时调用) */
    public void storeRefreshToken(String refreshToken, Long userId, String deviceFingerprint) {
        RefreshTokenMeta meta = new RefreshTokenMeta();
        meta.setUserId(userId);
        meta.setDeviceFingerprint(deviceFingerprint);
        meta.setIssuedAt(System.currentTimeMillis());
        meta.setLastActive(System.currentTimeMillis());

        String redisKey = CacheConstants.REFRESH_TOKEN_KEY + refreshToken;
        try {
            String json = objectMapper.writeValueAsString(meta);
            stringRedisTemplate
                    .opsForValue()
                    .set(redisKey, json, Duration.ofMillis(SLIDING_WINDOW_MS));

            // 维护用户设备索引 (可选，用于踢人)
            String deviceIndexKey = "user:devices:" + userId;
            stringRedisTemplate.opsForSet().add(deviceIndexKey, deviceFingerprint);
            stringRedisTemplate.expire(deviceIndexKey, Duration.ofDays(30));

            // 维护 Token -> Device 映射 (用于踢人)
            String tokenDeviceKey = "token:device:" + refreshToken;
            stringRedisTemplate
                    .opsForValue()
                    .set(tokenDeviceKey, deviceFingerprint, Duration.ofMillis(SLIDING_WINDOW_MS));
        } catch (JsonProcessingException e) {
            log.error("存储 Refresh Token 失败", e);
        }
    }

    /** 吊销用户所有会话 (踢人/安全熔断) */
    public void revokeAllUserSessions(Long userId) {
        String deviceIndexKey = "user:devices:" + userId;
        Set<String> devices = stringRedisTemplate.opsForSet().members(deviceIndexKey);

        if (devices != null) {
            for (String device : devices) {
                // 删除每个设备对应的 token
                String tokenKey = "token:refresh:" + device;
                stringRedisTemplate.delete(tokenKey);
            }
            // 删除设备索引
            stringRedisTemplate.delete(deviceIndexKey);
        }

        // 将用户加入临时黑名单，确保 Access Token 也立即失效
        // 黑名单有效期与 Access Token 剩余有效期一致 (最长 2 小时)
        String blacklistUserKey = "user:blacklist:" + userId;
        stringRedisTemplate.opsForValue().set(blacklistUserKey, "revoked", Duration.ofHours(2));

        log.warn("已吊销用户所有会话: userId={}", userId);
    }

    /** 令牌元数据内部类 */
    @lombok.Data
    public static class RefreshTokenMeta {
        private Long userId;
        private String deviceFingerprint;
        private long issuedAt;
        private long lastActive;
    }

    /** 令牌对 DTO */
    @lombok.Data
    @lombok.AllArgsConstructor
    public static class TokenPair {
        private String accessToken;
        private String refreshToken;
    }
}
