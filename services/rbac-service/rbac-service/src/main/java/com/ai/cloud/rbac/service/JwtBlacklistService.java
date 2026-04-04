package com.ai.cloud.rbac.service;

import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import com.ai.cloud.common.core.constants.Constants;
import com.ai.cloud.common.security.util.JwtUtil;

/** JWT 黑名单服务 用于处理 JWT 登出功能，将令牌加入黑名单以防止在有效期内继续使用 */
@Service
@lombok.RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class JwtBlacklistService {

    private final StringRedisTemplate redisTemplate;
    private final JwtUtil jwtUtil;

    /**
     * 将JWT令牌加入黑名单
     *
     * @param token JWT令牌
     * @return 是否成功加入黑名单
     */
    public boolean addToBlacklist(String token) {

        try {
            // 使用令牌的哈希值作为唯一标识符
            String tokenHash = getHash(token);

            // 获取令牌剩余有效时间
            long remainingTime = jwtUtil.getTokenRemainingTime(token);

            // 将令牌加入Redis黑名单，设置过期时间为剩余的有效时间
            // 这样可以确保令牌在原有过期时间之前都不能使用
            redisTemplate
                    .opsForValue()
                    .set(
                            Constants.JWT_BLACKLIST_PREFIX + tokenHash,
                            "blacklisted",
                            remainingTime,
                            TimeUnit.MILLISECONDS);

            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 检查令牌是否在黑名单中
     *
     * @param token JWT令牌
     * @return 是否在黑名单中
     */
    public boolean isInBlacklist(String token) {

        try {
            String tokenHash = getHash(token);

            String blacklisted =
                    redisTemplate.opsForValue().get(Constants.JWT_BLACKLIST_PREFIX + tokenHash);

            return "blacklisted".equals(blacklisted);
        } catch (Exception e) {
            e.printStackTrace();
            return false; // 发生异常时，默认为不在黑名单中
        }
    }

    /**
     * 从黑名单中移除令牌（一般情况下不会移除，除非有特殊需求）
     *
     * @param token JWT令牌
     * @return 是否成功移除
     */
    public boolean removeFromBlacklist(String token) {

        try {
            String tokenHash = getHash(token);

            redisTemplate.delete(Constants.JWT_BLACKLIST_PREFIX + tokenHash);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /** 获取令牌哈希值 */
    private String getHash(String token) {

        try {
            java.security.MessageDigest digest = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(token.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();

            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }

            return hexString.toString();
        } catch (Exception e) {
            throw new RuntimeException("生成令牌哈希值失败", e);
        }
    }
}
