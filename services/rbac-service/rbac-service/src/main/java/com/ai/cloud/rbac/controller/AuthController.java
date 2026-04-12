package com.ai.cloud.rbac.controller;

import java.time.Duration;
import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ai.cloud.common.cache.RedisUtil;
import com.ai.cloud.common.cache.lock.DistributedLock;
import com.ai.cloud.common.core.response.EnhancedResult;
import com.ai.cloud.common.id.snowflake.IdGenerator;
import com.ai.cloud.common.log.annotation.OperationLog;
import com.ai.cloud.common.security.exception.TokenAuthenticationException;
import com.ai.cloud.common.security.util.JwtUtil;
import com.ai.cloud.rbac.api.dto.AuthResponseDto;
import com.ai.cloud.rbac.api.dto.LoginDto;
import com.ai.cloud.rbac.api.dto.RefreshTokenDto;
import com.ai.cloud.rbac.common.CacheConstants;
import com.ai.cloud.rbac.dao.entity.Menu;
import com.ai.cloud.rbac.dao.entity.User;
import com.ai.cloud.rbac.service.IMenuService;
import com.ai.cloud.rbac.service.IUserService;
import com.ai.cloud.rbac.service.JwtBlacklistService;
import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.alibaba.csp.sentinel.slots.block.BlockException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 认证控制器 提供登录、注册、Token刷新等认证相关API接口 (已集成新通用组件)
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Slf4j
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final IUserService userService;
    private final JwtUtil jwtUtil;
    private final JwtBlacklistService jwtBlacklistService;
    private final IMenuService menuService;
    private final org.springframework.data.redis.core.StringRedisTemplate stringRedisTemplate;

    // 缓存键前缀已迁移至 CacheConstants
    private static final int MAX_LOGIN_ATTEMPTS = 5;

    /**
     * 用户登录
     *
     * @param loginDto 登录参数
     * @param request  请求对象
     * @return 登录响应
     */
    @PostMapping("/login")
    @OperationLog(
            description = "用户登录",
            type = com.ai.cloud.common.log.annotation.OperationLog.OperationType.LOGIN)
    @SentinelResource(value = "login", blockHandler = "loginBlockHandler")
    public EnhancedResult<AuthResponseDto> login(
            @Valid @RequestBody LoginDto loginDto, HttpServletRequest request) {

        String lockKey = CacheConstants.LOGIN_LOCK_KEY + loginDto.getUsername();
        String requestId = IdGenerator.nextIdStr();

        if (!DistributedLock.tryLock(lockKey, requestId, Duration.ofSeconds(5))) {
            return EnhancedResult.error("登录请求过于频繁，请稍后再试");
        }

        try {
            String failKey = CacheConstants.LOGIN_FAIL_KEY + loginDto.getUsername();
            Object failCount = RedisUtil.get(failKey);

            // 安全转换：Redis 可能将数字反序列化为 Integer 或 Long
            if (failCount != null && ((Number) failCount).longValue() >= MAX_LOGIN_ATTEMPTS) {
                return EnhancedResult.error("登录失败次数过多，账号已锁定30分钟");
            }

            // 1. 登录验证 (直接返回 User 对象，无需再查库)
            User user = userService.login(loginDto.getUsername(), loginDto.getPassword());

            // 2. 生成 Access Token
            boolean isAdmin = user.getRoleIds() != null && user.getRoleIds().contains("1");
            String accessToken =
                    jwtUtil.generateTokenWithFullClaims(
                            user.getUsername(), user.getId(), user.getDepartmentId(), isAdmin);

            // 3. 生成 Refresh Token
            String refreshToken = jwtUtil.generateRefreshToken(user.getUsername(), user.getId());
            // 存入 Redis，设置 7 天过期，用于实现可吊销
            stringRedisTemplate
                    .opsForValue()
                    .set(
                            CacheConstants.REFRESH_TOKEN_KEY + refreshToken,
                            String.valueOf(user.getId()),
                            java.time.Duration.ofDays(7));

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

            return EnhancedResult.success(response);

        } catch (Exception e) {
            String failKey = CacheConstants.LOGIN_FAIL_KEY + loginDto.getUsername();
            RedisUtil.increment(failKey);
            RedisUtil.expire(failKey, Duration.ofHours(1));
            throw e;
        } finally {
            DistributedLock.unlock(lockKey, requestId);
        }
    }

    /**
     * 用户登出 (操作日志 + 清理 Refresh Token)
     */
    @PostMapping("/logout")
    @OperationLog(module = "认证管理", type = OperationLog.OperationType.LOGOUT, description = "用户登出")
    public EnhancedResult<String> logout(HttpServletRequest request) {

        String authHeader = request.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);

            // 1. 将 Access Token 加入黑名单
            boolean addedToBlacklist = jwtBlacklistService.addToBlacklist(token);

            // 2. 尝试清理 Refresh Token (如果前端传了 Refresh Token 在 Header 或 Body 中)
            // 这里简单处理：登出通常由前端调用，前端应清理本地存储。
            // 如果需要服务端主动吊销，可从请求参数获取 refreshToken 并删除 Redis
        }

        return EnhancedResult.success("登出成功");
    }

    /**
     * 获取当前用户信息 (Redis 缓存)
     */
    @GetMapping("/info")
    @OperationLog(module = "认证管理", type = OperationLog.OperationType.QUERY, description = "获取用户信息")
    public EnhancedResult<User> getCurrentUserInfo(@RequestHeader("Authorization") String token) {

        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        String userIdStr =
                jwtUtil.getUserIdFromToken(token) != null
                        ? String.valueOf(jwtUtil.getUserIdFromToken(token))
                        : null;
        if (userIdStr != null) {
            Long userId = Long.parseLong(userIdStr);
            String userInfoKey = CacheConstants.USER_INFO_KEY + userId;

            User cachedUser = RedisUtil.get(userInfoKey, User.class);
            if (cachedUser != null) {
                return EnhancedResult.success(cachedUser);
            }
        }

        User user = userService.getCurrentUser(token);
        return EnhancedResult.success(user);
    }

    /**
     * 刷新令牌 (双 Token 机制 + Sentinel 限流)
     */
    @PostMapping("/refresh")
    @SentinelResource(value = "auth_refresh", blockHandler = "refreshBlockHandler")
    public EnhancedResult<AuthResponseDto> refreshToken(
            @Valid @RequestBody RefreshTokenDto refreshTokenDto) {

        String refreshToken = refreshTokenDto.getToken();
        String redisKey = CacheConstants.REFRESH_TOKEN_KEY + refreshToken;

        // 1. 校验 Refresh Token 是否在 Redis 中存在 (防吊销/注销)
        String userIdStr = stringRedisTemplate.opsForValue().get(redisKey);
        if (userIdStr == null) {
            throw new TokenAuthenticationException("登录已过期，请重新登录");
        }

        try {
            // 2. 验证 Refresh Token 签名和过期时间
            if (!jwtUtil.validateToken(refreshToken)) {
                throw new TokenAuthenticationException("无效的 Refresh Token");
            }

            // 3. 解析用户信息，生成新的 Access Token
            Long userId = jwtUtil.getUserIdFromToken(refreshToken);
            String username = jwtUtil.getUsernameFromToken(refreshToken);
            User user = userService.findByUsername(username);

            if (user == null || !user.getId().equals(userId)) {
                throw new TokenAuthenticationException("用户信息不匹配");
            }

            String newAccessToken =
                    jwtUtil.generateTokenWithFullClaims(
                            user.getUsername(),
                            user.getId(),
                            user.getDepartmentId(),
                            user.getRoleIds() != null && user.getRoleIds().contains("1"));

            // 4. (可选) 刷新 Refresh Token 的过期时间，保持活跃用户不掉线
            stringRedisTemplate.expire(redisKey, java.time.Duration.ofDays(7));

            AuthResponseDto response =
                    AuthResponseDto.builder()
                            .accessToken(newAccessToken)
                            .refreshToken(refreshToken) // 返回原 Refresh Token
                            .tokenType("Bearer")
                            .expiresIn(jwtUtil.getTokenRemainingTime(newAccessToken) / 1000)
                            .build();

            return EnhancedResult.success(response);
        } catch (io.jsonwebtoken.ExpiredJwtException e) {
            // Refresh Token 过期，清理 Redis
            stringRedisTemplate.delete(redisKey);
            throw new TokenAuthenticationException("Refresh Token 已过期，请重新登录");
        }
    }

    /**
     * 获取用户权限菜单树
     */
    @GetMapping("/permissions")
    public EnhancedResult<List<Menu>> getUserPermissions(
            @RequestHeader("Authorization") String token) {

        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        User user = userService.getCurrentUser(token);
        if (user == null) {
            throw new TokenAuthenticationException("用户未登录或令牌已过期");
        }

        String cacheKey = CacheConstants.USER_MENUS_KEY + user.getId();
        List<Menu> cachedMenus = RedisUtil.get(cacheKey, List.class);
        if (cachedMenus != null) {
            return EnhancedResult.success(cachedMenus);
        }

        List<Menu> menuTree = menuService.getUserMenuTree(user.getId());
        RedisUtil.set(cacheKey, menuTree, Duration.ofMinutes(30));
        return EnhancedResult.success(menuTree);
    }

    /**
     * Sentinel 登录接口降级方法 当触发流控规则时调用
     */
    public EnhancedResult<AuthResponseDto> loginBlockHandler(
            LoginDto loginDto, HttpServletRequest request, BlockException ex) {

        return EnhancedResult.error(429, "登录请求过于频繁，请稍后再试");
    }

}
