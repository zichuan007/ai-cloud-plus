package com.ai.cloud.rbac.service;

import java.time.Duration;
import java.util.Collections;
import java.util.Set;

import javax.annotation.PostConstruct;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.ai.cloud.common.cache.RedisUtil;
import com.ai.cloud.common.core.exception.BusinessException;
import com.ai.cloud.common.security.exception.TokenAuthenticationException;
import com.ai.cloud.common.security.util.JwtUtil;
import com.ai.cloud.rbac.common.CacheConstants;
import com.ai.cloud.rbac.dao.entity.User;
import com.ai.cloud.rbac.dao.mapper.UserMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 令牌生命周期管理服务 (V2.0 优化版) 负责 Access Token 和 Refresh Token 的签发、轮转、校验与吊销
 *
 * <p>优化点:
 *
 * <ul>
 *   <li>使用 Redis Lua 脚本保证 Token 轮转原子性，解决并发竞态问题
 *   <li>增加安全审计日志，便于异常追踪
 *   <li>优化吊销逻辑，使用 Lua 脚本批量删除
 * </ul>
 *
 * @author libin
 * @version V2.0
 * @since 2026-04-20
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TokenService {

    private final JwtUtil jwtUtil;
    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper objectMapper;
    private final UserMapper userMapper;
    private final IRoleService roleService;

    /** 绝对最大有效期：30 天 */
    private static final long ABSOLUTE_MAX_AGE_MS = 30L * 24 * 60 * 60 * 1000;

    /** 滑动窗口有效期：7 天 */
    private static final long SLIDING_WINDOW_MS = 7L * 24 * 60 * 60 * 1000;

    /** Token 轮转 Lua 脚本 (保证原子性) */
    private static final String TOKEN_ROTATION_LUA_SCRIPT =
            "-- Token 轮转 Lua 脚本\n"
                    + "-- KEYS[1]: 旧 Token Key\n"
                    + "-- KEYS[2]: 新 Token Key\n"
                    + "-- ARGV[1]: 新 Token 元数据 (JSON)\n"
                    + "-- ARGV[2]: TTL (秒)\n"
                    + "-- ARGV[3]: 设备索引 Key\n"
                    + "\n"
                    + "-- 1. 检查旧 Token 是否存在\n"
                    + "if redis.call('EXISTS', KEYS[1]) == 0 then\n"
                    + "    return 0  -- 旧 Token 不存在，轮转失败\n"
                    + "end\n"
                    + "\n"
                    + "-- 2. 获取旧 Token 元数据\n"
                    + "local oldMeta = redis.call('GET', KEYS[1])\n"
                    + "\n"
                    + "-- 3. 写入新 Token\n"
                    + "redis.call('SET', KEYS[2], ARGV[1], 'EX', ARGV[2])\n"
                    + "\n"
                    + "-- 4. 删除旧 Token\n"
                    + "redis.call('DEL', KEYS[1])\n"
                    + "\n"
                    + "-- 5. 更新设备索引 (删除旧 Token 引用，添加新 Token)\n"
                    + "if ARGV[3] ~= '' then\n"
                    + "    redis.call('SREM', ARGV[3], KEYS[1])\n"
                    + "    redis.call('SADD', ARGV[3], KEYS[2])\n"
                    + "end\n"
                    + "\n"
                    + "-- 6. 返回旧 Token 元数据 (供服务端校验)\n"
                    + "return oldMeta";

    /** 吊销会话 Lua 脚本 */
    private static final String REVOKE_SESSIONS_LUA_SCRIPT =
            "-- 吊销用户所有会话\n"
                    + "-- KEYS[1]: 设备索引 Key\n"
                    + "-- ARGV[1]: 用户黑名单 Key\n"
                    + "-- ARGV[2]: 黑名单 TTL (秒)\n"
                    + "\n"
                    + "-- 1. 获取所有设备\n"
                    + "local devices = redis.call('SMEMBERS', KEYS[1])\n"
                    + "\n"
                    + "-- 2. 删除每个设备对应的 Token\n"
                    + "for i, device in ipairs(devices) do\n"
                    + "    redis.call('DEL', device)\n"
                    + "end\n"
                    + "\n"
                    + "-- 3. 删除设备索引\n"
                    + "redis.call('DEL', KEYS[1])\n"
                    + "\n"
                    + "-- 4. 设置用户黑名单\n"
                    + "redis.call('SET', ARGV[1], 'revoked', 'EX', ARGV[2])\n"
                    + "\n"
                    + "return #devices";

    private DefaultRedisScript<String> tokenRotationScript;
    private DefaultRedisScript<Long> revokeSessionsScript;

    /** 初始化 Lua 脚本 */
    @PostConstruct
    public void initScripts() {
        tokenRotationScript = new DefaultRedisScript<>();
        tokenRotationScript.setScriptText(TOKEN_ROTATION_LUA_SCRIPT);
        tokenRotationScript.setResultType(String.class);

        revokeSessionsScript = new DefaultRedisScript<>();
        revokeSessionsScript.setScriptText(REVOKE_SESSIONS_LUA_SCRIPT);
        revokeSessionsScript.setResultType(Long.class);

        log.info("TokenService Lua 脚本初始化完成");
    }

    /**
     * 刷新令牌 (核心逻辑：原子轮转 + 绝对上限校验)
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
        if (deviceFingerprint == null || !deviceFingerprint.equals(meta.getDeviceFingerprint())) {
            log.error("设备指纹不匹配! 预期: {}, 实际: {}", meta.getDeviceFingerprint(), deviceFingerprint);
            // 安全熔断：检测到盗用，吊销该用户所有会话
            revokeAllUserSessions(meta.getUserId());
            throw new TokenAuthenticationException("检测到异常设备访问，已强制下线");
        }

        // 4. 令牌轮转 (Token Rotation) - 使用 Lua 脚本保证原子性
        String newRefreshToken = java.util.UUID.randomUUID().toString().replace("-", "");
        meta.setLastActive(now);

        String newRedisKey = CacheConstants.REFRESH_TOKEN_KEY + newRefreshToken;
        String deviceIndexKey = "user:devices:" + meta.getUserId();

        // TTL 取滑动窗口与绝对上限剩余时间的较小值
        long remainingAbsoluteMs = ABSOLUTE_MAX_AGE_MS - (now - meta.getIssuedAt());
        long effectiveTtlSec = Math.min(SLIDING_WINDOW_MS, remainingAbsoluteMs) / 1000;

        try {
            String newJson = objectMapper.writeValueAsString(meta);

            // 执行 Lua 脚本 (原子操作)
            @SuppressWarnings("unchecked")
            String oldMetaJson =
                    (String)
                            stringRedisTemplate.execute(
                                    tokenRotationScript,
                                    java.util.Arrays.asList(redisKey, newRedisKey),
                                    newJson,
                                    String.valueOf(effectiveTtlSec),
                                    deviceIndexKey);

            if (oldMetaJson == null) {
                // 轮转失败 (旧 Token 已被其他请求轮转)
                log.warn("Token 轮转失败，可能已被并发刷新: {}", oldRefreshToken);
                throw new TokenAuthenticationException("登录态已失效，请重新登录");
            }

        } catch (JsonProcessingException e) {
            log.error("序列化新 Refresh Token 元数据失败", e);
            throw new BusinessException("令牌刷新失败");
        }

        // 5. 重新查库获取完整用户信息，签发包含完整 Claims 的 Access Token
        User user = userMapper.selectById(meta.getUserId());
        if (user == null) {
            log.error("刷新令牌时用户不存在: userId={}", meta.getUserId());
            throw new TokenAuthenticationException("用户不存在，请重新登录");
        }
        boolean isAdmin = roleService.isUserAdmin(user.getId());
        Integer dataScope = roleService.getUserMaxDataScope(user.getId());

        // 刷新 dataScope 关联的部门 ID 缓存
        if (dataScope == 3 || dataScope == 5) {
            java.util.List<Long> dataScopeDeptIds =
                    roleService.getUserDataScopeDeptIds(user.getId(), dataScope);
            if (dataScopeDeptIds != null && !dataScopeDeptIds.isEmpty()) {
                String deptKey = "user:data_scope:depts:" + user.getId();
                RedisUtil.set(
                        deptKey, dataScopeDeptIds, 7200, java.util.concurrent.TimeUnit.SECONDS);
            }
        }

        // 刷新权限缓存
        if (isAdmin) {
            RedisUtil.set(
                    CacheConstants.USER_PERMISSIONS_KEY + user.getId(),
                    java.util.Collections.singletonList("*"),
                    7200,
                    java.util.concurrent.TimeUnit.SECONDS);
        } else {
            java.util.List<String> permissions = userMapper.selectPermissionsByUserId(user.getId());
            RedisUtil.set(
                    CacheConstants.USER_PERMISSIONS_KEY + user.getId(),
                    permissions,
                    7200,
                    java.util.concurrent.TimeUnit.SECONDS);
        }

        java.util.List<String> roleCodes = userMapper.selectRoleCodesByUserId(user.getId());
        String newAccessToken =
                jwtUtil.generateTokenWithFullClaims(
                        user.getUsername(),
                        user.getId(),
                        user.getDepartmentId(),
                        isAdmin,
                        dataScope,
                        roleCodes);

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

            // 维护用户设备索引 (用于踢人)，存完整 Redis Key 以匹配 Lua 脚本 DEL 操作
            String deviceIndexKey = "user:devices:" + userId;
            stringRedisTemplate.opsForSet().add(deviceIndexKey, redisKey);
            stringRedisTemplate.expire(deviceIndexKey, Duration.ofDays(30));

            // 维护 Token -> Device 映射 (用于踢人)
            String tokenDeviceKey = "token:device:" + refreshToken;
            stringRedisTemplate
                    .opsForValue()
                    .set(tokenDeviceKey, deviceFingerprint, Duration.ofMillis(SLIDING_WINDOW_MS));

            log.debug(
                    "存储 Refresh Token 成功: userId={}, token={}",
                    userId,
                    refreshToken.substring(0, 8) + "...");
        } catch (JsonProcessingException e) {
            log.error("存储 Refresh Token 失败", e);
            throw new BusinessException("登录过程中发生内部错误");
        }
    }

    /** 吊销用户所有会话 (踢人/安全熔断) - 使用 Lua 脚本批量操作 */
    public void revokeAllUserSessions(Long userId) {
        String deviceIndexKey = "user:devices:" + userId;
        String blacklistUserKey = "user:blacklist:" + userId;

        try {
            // 执行 Lua 脚本 (原子操作)
            Long revokedCount =
                    stringRedisTemplate.execute(
                            revokeSessionsScript,
                            Collections.singletonList(deviceIndexKey),
                            blacklistUserKey,
                            String.valueOf(2 * 60 * 60)); // 2 小时

            log.warn(
                    "已吊销用户所有会话: userId={}, revokedTokens={}",
                    userId,
                    revokedCount != null ? revokedCount : 0);
        } catch (Exception e) {
            log.error("吊销用户会话失败: userId={}", userId, e);
            // 降级处理：使用原有逻辑
            revokeAllUserSessionsFallback(userId);
        }
    }

    /** 吊销用户所有会话 (降级方案) */
    private void revokeAllUserSessionsFallback(Long userId) {
        String deviceIndexKey = "user:devices:" + userId;
        Set<String> devices = stringRedisTemplate.opsForSet().members(deviceIndexKey);

        if (devices != null) {
            for (String device : devices) {
                stringRedisTemplate.delete(device);
            }
            stringRedisTemplate.delete(deviceIndexKey);
        }

        String blacklistUserKey = "user:blacklist:" + userId;
        stringRedisTemplate.opsForValue().set(blacklistUserKey, "revoked", Duration.ofHours(2));

        log.warn("已吊销用户所有会话 (降级): userId={}", userId);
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
