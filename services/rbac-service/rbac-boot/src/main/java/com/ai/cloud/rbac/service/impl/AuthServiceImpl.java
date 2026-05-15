package com.ai.cloud.rbac.service.impl;

import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import org.springframework.stereotype.Service;

import com.ai.cloud.common.cache.RedisUtil;
import com.ai.cloud.common.cache.lock.DistributedLock;
import com.ai.cloud.common.core.exception.BusinessException;
import com.ai.cloud.common.id.snowflake.IdGenerator;
import com.ai.cloud.common.security.exception.TokenAuthenticationException;
import com.ai.cloud.common.security.util.JwtUtil;
import com.ai.cloud.rbac.api.dto.AuthResponseDto;
import com.ai.cloud.rbac.api.dto.LoginDto;
import com.ai.cloud.rbac.common.CacheConstants;
import com.ai.cloud.rbac.common.SecurityConstants;
import com.ai.cloud.rbac.dao.entity.User;
import com.ai.cloud.rbac.service.AuthService;
import com.ai.cloud.rbac.service.IRoleService;
import com.ai.cloud.rbac.service.IUserService;
import com.ai.cloud.rbac.service.JwtBlacklistService;
import com.ai.cloud.rbac.service.TokenService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 认证服务实现
 *
 * @author libin
 * @version V1.0
 * @since 2026-05-14
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final IUserService userService;
    private final IRoleService roleService;
    private final JwtUtil jwtUtil;
    private final JwtBlacklistService jwtBlacklistService;
    private final TokenService tokenService;

    @Override
    public AuthResponseDto login(LoginDto loginDto, String deviceFingerprint) {
        String lockKey = CacheConstants.LOGIN_LOCK_KEY + loginDto.getUsername();
        String requestId = IdGenerator.nextIdStr();

        if (!DistributedLock.tryLock(lockKey, requestId, Duration.ofSeconds(5))) {
            throw new BusinessException("登录请求过于频繁，请稍后再试");
        }

        try {
            String failKey = CacheConstants.LOGIN_FAIL_KEY + loginDto.getUsername();
            Object failCount = RedisUtil.get(failKey);

            if (failCount != null
                    && ((Number) failCount).longValue() >= SecurityConstants.MAX_LOGIN_ATTEMPTS) {
                throw new BusinessException("登录失败次数过多，账号已锁定30分钟");
            }

            User user = userService.login(loginDto.getUsername(), loginDto.getPassword());

            Integer dataScope = roleService.getUserMaxDataScope(user.getId());

            List<Long> dataScopeDeptIds = null;
            if (dataScope == 3 || dataScope == 5) {
                dataScopeDeptIds = roleService.getUserDataScopeDeptIds(user.getId(), dataScope);
                if (dataScopeDeptIds != null && !dataScopeDeptIds.isEmpty()) {
                    String key = "user:data_scope:depts:" + user.getId();
                    RedisUtil.set(key, dataScopeDeptIds, 7200, TimeUnit.SECONDS);
                }
            }

            boolean isAdmin = roleService.isUserAdmin(user.getId());
            List<String> roleCodes = userService.findRoleCodesByUserId(user.getId());
            String accessToken =
                    jwtUtil.generateTokenWithFullClaims(
                            user.getUsername(),
                            user.getId(),
                            user.getDepartmentId(),
                            isAdmin,
                            dataScope,
                            roleCodes);

            // 缓存用户权限标识到 Redis
            if (isAdmin) {
                RedisUtil.set(
                        CacheConstants.USER_PERMISSIONS_KEY + user.getId(),
                        Collections.singletonList("*"),
                        7200,
                        TimeUnit.SECONDS);
            } else {
                List<String> permissions = userService.findPermissionsByUserId(user.getId());
                RedisUtil.set(
                        CacheConstants.USER_PERMISSIONS_KEY + user.getId(),
                        permissions,
                        7200,
                        TimeUnit.SECONDS);
            }

            String refreshToken = UUID.randomUUID().toString().replace("-", "");
            tokenService.storeRefreshToken(refreshToken, user.getId(), deviceFingerprint);

            RedisUtil.delete(failKey);

            AuthResponseDto response =
                    AuthResponseDto.builder()
                            .accessToken(accessToken)
                            .refreshToken(refreshToken)
                            .tokenType("Bearer")
                            .expiresIn(jwtUtil.getTokenRemainingTime(accessToken) / 1000)
                            .build();

            response.setUserId(user.getId());
            response.setUsername(user.getUsername());

            String userInfoKey = CacheConstants.USER_INFO_KEY + user.getId();
            RedisUtil.set(userInfoKey, user, Duration.ofMinutes(30));

            return response;

        } catch (TokenAuthenticationException e) {
            String failKey = CacheConstants.LOGIN_FAIL_KEY + loginDto.getUsername();
            RedisUtil.increment(failKey);
            RedisUtil.expire(failKey, Duration.ofHours(1));
            throw e;
        } finally {
            DistributedLock.unlock(lockKey, requestId);
        }
    }

    @Override
    public void logout(String token) {
        if (token == null || token.isEmpty()) {
            return;
        }

        jwtBlacklistService.addToBlacklist(token);

        try {
            Long userId = jwtUtil.getUserIdFromToken(token);
            if (userId != null) {
                // 吊销该用户所有 Refresh Token，防止攻击者用已泄露的 RT 换取新 AT
                tokenService.revokeAllUserSessions(userId);
                RedisUtil.delete("user:data_scope:depts:" + userId);
                RedisUtil.delete(CacheConstants.USER_PERMISSIONS_KEY + userId);
                RedisUtil.delete(CacheConstants.USER_INFO_KEY + userId);
                RedisUtil.delete(CacheConstants.USER_MENUS_KEY + userId);
            }
        } catch (Exception e) {
            log.warn("清理缓存失败: {}", e.getMessage());
        }
    }
}
