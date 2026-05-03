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
import com.ai.cloud.common.cache.lock.DistributedLock;
import com.ai.cloud.common.core.response.EnhancedResult;
import com.ai.cloud.common.id.snowflake.IdGenerator;
import com.ai.cloud.common.log.annotation.OperationLog;
import com.ai.cloud.common.security.util.JwtUtil;
import com.ai.cloud.common.security.util.UserContextHolder;
import com.ai.cloud.rbac.api.dto.AuthResponseDto;
import com.ai.cloud.rbac.api.dto.LoginDto;
import com.ai.cloud.rbac.api.dto.RefreshRequest;
import com.ai.cloud.rbac.common.CacheConstants;
import com.ai.cloud.rbac.common.SecurityConstants;
import com.ai.cloud.rbac.converter.AuthConverter;
import com.ai.cloud.rbac.dao.entity.Menu;
import com.ai.cloud.rbac.dao.entity.User;
import com.ai.cloud.rbac.service.IMenuService;
import com.ai.cloud.rbac.service.IUserService;
import com.ai.cloud.rbac.service.JwtBlacklistService;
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
    private final JwtUtil jwtUtil;
    private final JwtBlacklistService jwtBlacklistService;
    private final IMenuService menuService;
    private final TokenService tokenService;
    private final AuthConverter authConverter;
    private final com.ai.cloud.rbac.service.IRoleService roleService;

    // 缓存键前缀已迁移至 CacheConstants

    /**
     * 用户登录
     *
     * @param loginDto 登录参数
     * @param request 请求对象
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
            if (failCount != null
                    && ((Number) failCount).longValue() >= SecurityConstants.MAX_LOGIN_ATTEMPTS) {
                return EnhancedResult.error("登录失败次数过多，账号已锁定30分钟");
            }

            // 1. 登录验证 (直接返回 User 对象，无需再查库)
            User user = userService.login(loginDto.getUsername(), loginDto.getPassword());

            // 2. 查询用户数据权限范围
            Integer dataScope = roleService.getUserMaxDataScope(user.getId());

            // 3. 查询数据权限关联的部门 ID 列表 (dataScope=3 或 5 时需要)
            java.util.List<Long> dataScopeDeptIds = null;
            if (dataScope == 3 || dataScope == 5) {
                dataScopeDeptIds = roleService.getUserDataScopeDeptIds(user.getId(), dataScope);
                // 存入 Redis，过期时间与 Token 一致
                if (dataScopeDeptIds != null && !dataScopeDeptIds.isEmpty()) {
                    String key = "user:data_scope:depts:" + user.getId();
                    com.ai.cloud.common.cache.RedisUtil.set(
                            key, dataScopeDeptIds, 7200, java.util.concurrent.TimeUnit.SECONDS);
                }
            }

            // 4. 生成 Access Token (包含 dataScope)
            boolean isAdmin = user.getRoleIds() != null && user.getRoleIds().contains("1");
            String accessToken =
                    jwtUtil.generateTokenWithFullClaims(
                            user.getUsername(),
                            user.getId(),
                            user.getDepartmentId(),
                            isAdmin,
                            dataScope);

            // 3. 生成 Refresh Token (UUID)
            String refreshToken = java.util.UUID.randomUUID().toString().replace("-", "");

            // 4. 存储 Refresh Token 元数据 (使用 TokenService)
            String deviceFingerprint = generateDeviceFingerprint(request);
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
            // 兼容带 Bearer 前缀和不带前缀的情况
            String token = authHeader.startsWith("Bearer ") ? authHeader.substring(7) : authHeader;

            // 1. 将 Access Token 加入黑名单
            boolean addedToBlacklist = jwtBlacklistService.addToBlacklist(token);

            // 2. 清理数据权限缓存
            try {
                Long userId = jwtUtil.getUserIdFromToken(token);
                if (userId != null) {
                    com.ai.cloud.common.cache.RedisUtil.delete("user:data_scope:depts:" + userId);
                }
            } catch (Exception e) {
                log.warn("清理数据权限缓存失败: {}", e.getMessage());
            }

            // 3. 尝试清理 Refresh Token (如果前端传了 Refresh Token 在 Header 或 Body 中)
            // 这里简单处理：登出通常由前端调用，前端应清理本地存储。
            // 如果需要服务端主动吊销，可从请求参数获取 refreshToken 并删除 Redis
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
