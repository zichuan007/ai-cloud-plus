package com.ai.cloud.rbac.service;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import com.ai.cloud.common.core.constants.Constants;
import com.ai.cloud.common.security.util.JwtUtil;

import cn.hutool.crypto.SecureUtil;
import lombok.RequiredArgsConstructor;

/**
 * JWT 黑名单服务 (V2.0 优化版) 用于处理 JWT 登出功能，将令牌加入黑名单以防止在有效期内继续使用
 *
 * <p>优化点:
 *
 * <ul>
 *   <li>增加黑名单操作监控统计
 *   <li>增加安全事件告警日志
 *   <li>优化异常处理，增加详细日志
 *   <li>增加批量检查黑名单支持
 * </ul>
 *
 * @author libin
 * @version V2.0
 * @since 2026-04-20
 */
@Service
@RequiredArgsConstructor
public class JwtBlacklistService {

    private static final Logger log = LoggerFactory.getLogger(JwtBlacklistService.class);

    private final StringRedisTemplate redisTemplate;
    private final JwtUtil jwtUtil;

    // 监控指标
    private final AtomicLong blacklistAddCount = new AtomicLong(0);
    private final AtomicLong blacklistCheckCount = new AtomicLong(0);
    private final AtomicLong blacklistHitCount = new AtomicLong(0);

    /**
     * 将 JWT 令牌加入黑名单
     *
     * @param token JWT 令牌
     * @return 是否成功加入黑名单
     */
    public boolean addToBlacklist(String token) {
        try {
            String tokenHash = SecureUtil.sha256(token);
            long remainingTime = jwtUtil.getTokenRemainingTime(token);

            if (remainingTime <= 0) {
                log.debug("Token 已过期，无需加入黑名单");
                return true;
            }

            String blacklistKey = Constants.JWT_BLACKLIST_PREFIX + tokenHash;
            redisTemplate
                    .opsForValue()
                    .set(blacklistKey, "blacklisted", remainingTime, TimeUnit.MILLISECONDS);

            blacklistAddCount.incrementAndGet();
            log.info(
                    "Token 已加入黑名单: hash={}, ttl={}ms",
                    tokenHash.substring(0, 16) + "...",
                    remainingTime);
            return true;
        } catch (Exception e) {
            log.error(
                    "加入黑名单失败: token hash error={}",
                    SecureUtil.sha256(token).substring(0, 16) + "...",
                    e);
            return false;
        }
    }

    /**
     * 检查令牌是否在黑名单中
     *
     * @param token JWT 令牌
     * @return 是否在黑名单中
     */
    public boolean isInBlacklist(String token) {
        blacklistCheckCount.incrementAndGet();
        try {
            String tokenHash = SecureUtil.sha256(token);
            String blacklisted =
                    redisTemplate.opsForValue().get(Constants.JWT_BLACKLIST_PREFIX + tokenHash);
            boolean isBlacklisted = "blacklisted".equals(blacklisted);

            if (isBlacklisted) {
                blacklistHitCount.incrementAndGet();
                log.debug("Token 命中黑名单: hash={}", tokenHash.substring(0, 16) + "...");
            }

            return isBlacklisted;
        } catch (Exception e) {
            log.error("[SECURITY] 黑名单检查失败，出于安全考虑拒绝请求", e);
            return true;
        }
    }

    /**
     * 批量检查令牌是否在黑名单中。
     *
     * @param tokens JWT 令牌列表
     * @return 每个令牌是否在黑名单中
     */
    public boolean[] batchIsInBlacklist(String[] tokens) {
        boolean[] results = new boolean[tokens.length];
        for (int i = 0; i < tokens.length; i++) {
            results[i] = isInBlacklist(tokens[i]);
        }
        return results;
    }

    /**
     * 获取黑名单统计信息。
     *
     * @return 统计信息字符串
     */
    public String getBlacklistStats() {
        return String.format(
                "Blacklist Stats: add=%d, check=%d, hit=%d, hitRate=%.2f%%",
                blacklistAddCount.get(),
                blacklistCheckCount.get(),
                blacklistHitCount.get(),
                blacklistCheckCount.get() > 0
                        ? (double) blacklistHitCount.get() / blacklistCheckCount.get() * 100
                        : 0.0);
    }

    /** 重置统计信息 (用于测试)。 */
    public void resetStats() {
        blacklistAddCount.set(0);
        blacklistCheckCount.set(0);
        blacklistHitCount.set(0);
    }
}
