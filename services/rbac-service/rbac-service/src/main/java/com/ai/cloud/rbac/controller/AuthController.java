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
import com.ai.cloud.common.limit.annotation.RateLimit;
import com.ai.cloud.common.log.annotation.OperationLog;
import com.ai.cloud.common.security.exception.TokenAuthenticationException;
import com.ai.cloud.common.security.util.JwtUtil;
import com.ai.cloud.rbac.api.dto.AuthResponseDto;
import com.ai.cloud.rbac.api.dto.LoginDto;
import com.ai.cloud.rbac.api.dto.RefreshTokenDto;
import com.ai.cloud.rbac.dao.entity.Menu;
import com.ai.cloud.rbac.dao.entity.User;
import com.ai.cloud.rbac.service.IMenuService;
import com.ai.cloud.rbac.service.IUserService;
import com.ai.cloud.rbac.service.JwtBlacklistService;

/**
 * 认证控制器 提供登录、注册、Token刷新等认证相关API接口 (已集成新通用组件)
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final IUserService userService;
    private final JwtUtil jwtUtil;
    private final JwtBlacklistService jwtBlacklistService;
    private final IMenuService menuService;

    private static final String LOGIN_LOCK_PREFIX = "login:lock:";
    private static final int MAX_LOGIN_ATTEMPTS = 5;
    private static final Duration LOGIN_LOCK_DURATION = Duration.ofMinutes(30);

    public AuthController(
            IUserService userService,
            JwtUtil jwtUtil,
            JwtBlacklistService jwtBlacklistService,
            IMenuService menuService) {

        this.userService = userService;
        this.jwtUtil = jwtUtil;
        this.jwtBlacklistService = jwtBlacklistService;
        this.menuService = menuService;
    }

    /** 用户登录 (限流 + 分布式锁防并发) */
    @PostMapping("/login")
    @RateLimit(key = "auth:login", limit = 20, period = 60)
    @OperationLog(
            module = "认证管理",
            type = OperationLog.OperationType.LOGIN,
            description = "用户登录",
            recordParams = true)
    public EnhancedResult<AuthResponseDto> login(
            @Valid @RequestBody LoginDto loginDto, HttpServletRequest request) {

        String lockKey = LOGIN_LOCK_PREFIX + loginDto.getUsername();
        String requestId = IdGenerator.nextIdStr();

        if (!DistributedLock.tryLock(lockKey, requestId, Duration.ofSeconds(5))) {
            return EnhancedResult.error("登录请求过于频繁，请稍后再试");
        }

        try {
            String failKey = "login:fail:" + loginDto.getUsername();
            Object failCount = RedisUtil.get(failKey);

            if (failCount != null && (Long) failCount >= MAX_LOGIN_ATTEMPTS) {
                return EnhancedResult.error("登录失败次数过多，账号已锁定30分钟");
            }

            String accessToken = userService.login(loginDto.getUsername(), loginDto.getPassword());

            RedisUtil.delete(failKey);

            AuthResponseDto response =
                    AuthResponseDto.builder()
                            .accessToken(accessToken)
                            .tokenType("Bearer")
                            .expiresIn(jwtUtil.getTokenRemainingTime(accessToken) / 1000)
                            .build();

            User user = userService.findByUsername(loginDto.getUsername());
            if (user != null) {
                response.setUserId(user.getId());
                response.setUsername(user.getUsername());

                String userInfoKey = "user:info:" + user.getId();
                RedisUtil.set(userInfoKey, user, Duration.ofMinutes(30));
            }

            return EnhancedResult.success(response);

        } catch (Exception e) {
            String failKey = "login:fail:" + loginDto.getUsername();
            RedisUtil.increment(failKey);
            RedisUtil.expire(failKey, Duration.ofHours(1));
            throw e;
        } finally {
            DistributedLock.unlock(lockKey, requestId);
        }
    }

    /** 用户登出 (操作日志) */
    @PostMapping("/logout")
    @OperationLog(module = "认证管理", type = OperationLog.OperationType.LOGOUT, description = "用户登出")
    public EnhancedResult<String> logout(HttpServletRequest request) {

        String authHeader = request.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);

            boolean addedToBlacklist = jwtBlacklistService.addToBlacklist(token);

            if (addedToBlacklist) {
                return EnhancedResult.success("登出成功，令牌已失效");
            } else {
                return EnhancedResult.success("登出成功");
            }
        } else {
            return EnhancedResult.success("登出成功");
        }
    }

    /** 获取当前用户信息 (Redis 缓存) */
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
            String userInfoKey = "user:info:" + userId;

            User cachedUser = RedisUtil.get(userInfoKey, User.class);
            if (cachedUser != null) {
                return EnhancedResult.success(cachedUser);
            }
        }

        User user = userService.getCurrentUser(token);
        return EnhancedResult.success(user);
    }

    /** 刷新令牌 */
    @PostMapping("/refresh")
    @RateLimit(key = "auth:refresh", limit = 10, period = 60)
    public EnhancedResult<AuthResponseDto> refreshToken(
            @Valid @RequestBody RefreshTokenDto refreshTokenDto) {

        if (userService.isTokenValidForRefresh(refreshTokenDto.getToken())) {
            String newToken = userService.refreshToken(refreshTokenDto.getToken());

            Long expiresIn = jwtUtil.getTokenRemainingTime(newToken) / 1000;

            AuthResponseDto response =
                    AuthResponseDto.builder()
                            .accessToken(newToken)
                            .tokenType("Bearer")
                            .expiresIn(expiresIn)
                            .build();

            return EnhancedResult.success(response);
        } else {
            throw new TokenAuthenticationException("无效的令牌，无法刷新");
        }
    }

    /** 获取用户权限菜单树 */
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

        String cacheKey = "user:menus:" + user.getId();
        List<Menu> cachedMenus = RedisUtil.get(cacheKey, List.class);
        if (cachedMenus != null) {
            return EnhancedResult.success(cachedMenus);
        }

        List<Menu> menuTree = menuService.getUserMenuTree(user.getId());
        RedisUtil.set(cacheKey, menuTree, Duration.ofMinutes(30));

        return EnhancedResult.success(menuTree);
    }
}
