package com.ai.cloud.rbac.controller;

import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ai.cloud.common.core.controller.BaseController;
import com.ai.cloud.common.core.response.EnhancedResult;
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
 * 认证控制器 提供登录、注册、Token刷新等认证相关API接口
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@RestController
@RequestMapping("/auth")
public class AuthController extends BaseController {

    private final IUserService userService;
    private final JwtUtil jwtUtil;
    private final JwtBlacklistService jwtBlacklistService;
    private final IMenuService menuService;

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

    /** 用户登录 */
    @PostMapping("/login")
    public EnhancedResult<AuthResponseDto> login(@Valid @RequestBody LoginDto loginDto) {

        // 登录并获取访问令牌
        String accessToken = userService.login(loginDto.getUsername(), loginDto.getPassword());

        // 这里我们返回访问令牌和用户信息
        AuthResponseDto response =
                AuthResponseDto.builder()
                        .accessToken(accessToken)
                        .tokenType("Bearer")
                        .expiresIn(jwtUtil.getTokenRemainingTime(accessToken) / 1000) // 计算剩余时间（秒）
                        .build();

        // 获取用户信息
        User user = userService.findByUsername(loginDto.getUsername());
        if (user != null) {
            response.setUserId(user.getId());
            response.setUsername(user.getUsername());
        }

        return EnhancedResult.success(response);
    }

    /** 用户登出 */
    @PostMapping("/logout")
    public EnhancedResult<String> logout(HttpServletRequest request) {
        // 从请求头中获取JWT令牌
        String authHeader = request.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            // 提取令牌（去掉Bearer前缀）
            String token = authHeader.substring(7);

            // 将令牌加入黑名单，防止在有效期内继续使用
            boolean addedToBlacklist = jwtBlacklistService.addToBlacklist(token);

            if (addedToBlacklist) {
                return EnhancedResult.success("登出成功，令牌已失效");
            } else {
                // 即使加入黑名单失败，也返回成功，因为可能是令牌已经过期等情况
                return EnhancedResult.success("登出成功");
            }
        } else {
            return EnhancedResult.success("登出成功");
        }
    }

    /** 获取当前用户信息 */
    @GetMapping("/info")
    public EnhancedResult<User> getCurrentUserInfo(@RequestHeader("Authorization") String token) {
        // 移除Bearer前缀
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        User user = userService.getCurrentUser(token);
        return EnhancedResult.success(user);
    }

    /** 刷新令牌 */
    @PostMapping("/refresh")
    public EnhancedResult<AuthResponseDto> refreshToken(
            @Valid @RequestBody RefreshTokenDto refreshTokenDto) {

        // 验证当前令牌是否有效且即将过期
        if (userService.isTokenValidForRefresh(refreshTokenDto.getToken())) {
            // 重新生成新令牌
            String newToken = userService.refreshToken(refreshTokenDto.getToken());

            // 计算过期时间（秒）
            Long expiresIn = jwtUtil.getTokenRemainingTime(newToken) / 1000;

            AuthResponseDto response =
                    AuthResponseDto.builder()
                            .accessToken(newToken)
                            .tokenType("Bearer")
                            .expiresIn(expiresIn)
                            .build();

            return EnhancedResult.success(response);
        } else {
            // 这里会抛出异常，由全局异常处理器处理
            throw new TokenAuthenticationException("无效的令牌，无法刷新");
        }
    }

    /** 获取用户权限菜单树 */
    @GetMapping("/permissions")
    public EnhancedResult<List<Menu>> getUserPermissions(
            @RequestHeader("Authorization") String token) {
        // 移除Bearer前缀
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        // 获取当前用户
        User user = userService.getCurrentUser(token);
        if (user == null) {
            throw new TokenAuthenticationException("用户未登录或令牌已过期");
        }

        // 获取用户菜单权限树
        List<Menu> menuTree = menuService.getUserMenuTree(user.getId());
        return EnhancedResult.success(menuTree);
    }
}
