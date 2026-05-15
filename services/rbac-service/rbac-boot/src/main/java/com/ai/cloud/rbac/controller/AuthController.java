package com.ai.cloud.rbac.controller;

import java.time.Duration;
import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.alibaba.csp.sentinel.slots.block.BlockException;

import com.ai.cloud.common.cache.RedisUtil;
import com.ai.cloud.common.core.response.EnhancedResult;
import com.ai.cloud.common.log.annotation.OperationLog;
import com.ai.cloud.common.security.util.JwtUtil;
import com.ai.cloud.common.security.util.UserContextHolder;
import com.ai.cloud.rbac.api.dto.AuthResponseDto;
import com.ai.cloud.rbac.api.dto.LoginDto;
import com.ai.cloud.rbac.api.dto.RefreshRequest;
import com.ai.cloud.rbac.common.CacheConstants;
import com.ai.cloud.rbac.converter.AuthConverter;
import com.ai.cloud.rbac.dao.entity.Menu;
import com.ai.cloud.rbac.dao.entity.User;
import com.ai.cloud.rbac.service.AuthService;
import com.ai.cloud.rbac.service.IMenuService;
import com.ai.cloud.rbac.service.IUserService;
import com.ai.cloud.rbac.service.TokenService;
import com.ai.cloud.rbac.service.TokenService.TokenPair;
import com.ai.cloud.rbac.vo.MenuTreeVO;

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
@RequestMapping("/rbac/auth")
@RequiredArgsConstructor
public class AuthController {

    private final IUserService userService;
    private final AuthService authService;
    private final JwtUtil jwtUtil;
    private final IMenuService menuService;
    private final TokenService tokenService;
    private final AuthConverter authConverter;

    /**
     * 用户登录
     *
     * @param loginDto 登录参数
     * @param request 请求对象
     * @return 登录响应
     */
    @PostMapping("/login")
    @OperationLog(description = "用户登录", type = OperationLog.OperationType.LOGIN)
    @SentinelResource(value = "login", blockHandler = "loginBlockHandler")
    public EnhancedResult<AuthResponseDto> login(
            @Valid @RequestBody LoginDto loginDto, HttpServletRequest request) {

        String deviceFingerprint = generateDeviceFingerprint(request);
        AuthResponseDto response = authService.login(loginDto, deviceFingerprint);
        return EnhancedResult.success(response);
    }

    /**
     * 用户登出 (操作日志 + 清理 Refresh Token)
     *
     * @param request HTTP请求对象
     * @return EnhancedResult<String> 操作结果信息
     * @author libin
     * @date 2026-04-17 00:00
     */
    @PostMapping("/logout")
    @OperationLog(module = "认证管理", type = OperationLog.OperationType.LOGOUT, description = "用户登出")
    public EnhancedResult<String> logout(HttpServletRequest request) {

        String authHeader = request.getHeader("Authorization");
        if (authHeader != null) {
            String token = authHeader.startsWith("Bearer ") ? authHeader.substring(7) : authHeader;
            authService.logout(token);
        }

        return EnhancedResult.success("登出成功");
    }

    /**
     * 获取当前用户信息 (使用网关透传的用户上下文)
     *
     * @return EnhancedResult<User> 当前用户详情数据
     * @author libin
     * @date 2026-04-17 00:00
     */
    @GetMapping("/info")
    public EnhancedResult<User> getCurrentUserInfo() {
        Long userId = UserContextHolder.getCurrentUserId();
        if (userId == null) {
            return EnhancedResult.unauthorized("用户未登录");
        }

        String userInfoKey = CacheConstants.USER_INFO_KEY + userId;
        User cachedUser = RedisUtil.get(userInfoKey, User.class);
        if (cachedUser != null) {
            return EnhancedResult.success(cachedUser);
        }

        User user = userService.getById(userId);
        return EnhancedResult.success(user);
    }

    /**
     * 刷新令牌 (双 Token 机制 + Sentinel 限流 + 令牌轮转)
     *
     * @param refreshRequest 刷新令牌请求对象（包含 refreshToken）
     * @param request HTTP请求对象
     * @return EnhancedResult<AuthResponseDto> 新的令牌对数据
     * @author libin
     * @date 2026-04-17 00:00
     */
    @PostMapping("/refresh")
    @SentinelResource(value = "auth_refresh", blockHandler = "refreshBlockHandler")
    public EnhancedResult<AuthResponseDto> refreshToken(
            @Valid @RequestBody RefreshRequest refreshRequest, HttpServletRequest request) {

        // 使用 TokenService 进行刷新 (包含轮转、设备校验、绝对上限校验)
        String deviceFingerprint = generateDeviceFingerprint(request);
        TokenPair pair = tokenService.refresh(refreshRequest.getRefreshToken(), deviceFingerprint);

        // 获取用户信息用于响应
        Long userId = jwtUtil.getUserIdFromToken(pair.getAccessToken());
        User user = userService.getById(userId);

        AuthResponseDto response =
                AuthResponseDto.builder()
                        .accessToken(pair.getAccessToken())
                        .refreshToken(pair.getRefreshToken())
                        .tokenType("Bearer")
                        .expiresIn(jwtUtil.getTokenRemainingTime(pair.getAccessToken()) / 1000)
                        .build();

        if (user != null) {
            response.setUserId(user.getId());
            response.setUsername(user.getUsername());
        }

        return EnhancedResult.success(response);
    }

    /**
     * 获取用户权限菜单树 (使用网关透传的用户上下文)
     *
     * @return EnhancedResult<List<MenuTreeVO>> 用户权限菜单树数据
     * @author libin
     * @date 2026-04-17 00:00
     */
    @GetMapping("/permissions")
    public EnhancedResult<List<MenuTreeVO>> getUserPermissions() {
        Long userId = UserContextHolder.getCurrentUserId();
        if (userId == null) {
            return EnhancedResult.unauthorized("用户未登录");
        }

        String cacheKey = CacheConstants.USER_MENUS_KEY + userId;
        List<MenuTreeVO> cachedMenus = RedisUtil.get(cacheKey, List.class);
        if (cachedMenus != null) {
            return EnhancedResult.success(cachedMenus);
        }

        List<Menu> menuTree = menuService.getUserMenuTree(userId);
        List<MenuTreeVO> voTree = authConverter.toMenuTreeVOList(menuTree);
        RedisUtil.set(cacheKey, voTree, Duration.ofMinutes(30));
        return EnhancedResult.success(voTree);
    }

    /** Sentinel 登录接口降级方法 当触发流控规则时调用 */
    public EnhancedResult<AuthResponseDto> loginBlockHandler(
            LoginDto loginDto, HttpServletRequest request, BlockException ex) {

        return EnhancedResult.error(429, "登录请求过于频繁，请稍后再试");
    }

    /** Sentinel 刷新接口降级方法 */
    public EnhancedResult<AuthResponseDto> refreshBlockHandler(
            RefreshRequest req, HttpServletRequest request, BlockException ex) {
        return EnhancedResult.error(429, "刷新请求过于频繁，请稍后再试");
    }

    /** 生成设备指纹 (用于绑定 Refresh Token) */
    private String generateDeviceFingerprint(HttpServletRequest request) {
        String ua = request.getHeader("User-Agent");
        String ip = request.getRemoteAddr();
        return (ua != null ? ua : "unknown") + "|" + ip;
    }
}
