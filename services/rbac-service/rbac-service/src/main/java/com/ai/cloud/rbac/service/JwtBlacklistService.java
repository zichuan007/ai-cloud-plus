package com.ai.cloud.rbac.service;

import java.util.concurrent.TimeUnit;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import com.ai.cloud.common.core.constants.Constants;
import com.ai.cloud.common.security.util.JwtUtil;

import cn.hutool.crypto.SecureUtil;
import lombok.RequiredArgsConstructor;

/**
 * JWT 黑名单服务 用于处理 JWT 登出功能，将令牌加入黑名单以防止在有效期内继续使用
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-19
 */
@Service
@RequiredArgsConstructor
public class JwtBlacklistService {

    private final StringRedisTemplate redisTemplate;
    private final JwtUtil jwtUtil;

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
            redisTemplate
                    .opsForValue()
                    .set(
                            Constants.JWT_BLACKLIST_PREFIX + tokenHash,
                            "blacklisted",
                            remainingTime,
                            TimeUnit.MILLISECONDS);
            return true;
        } catch (Exception e) {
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
        try {
            String tokenHash = SecureUtil.sha256(token);
            String blacklisted =
                    redisTemplate.opsForValue().get(Constants.JWT_BLACKLIST_PREFIX + tokenHash);
            return "blacklisted".equals(blacklisted);
        } catch (Exception e) {
            return false;
        }
    }
}
