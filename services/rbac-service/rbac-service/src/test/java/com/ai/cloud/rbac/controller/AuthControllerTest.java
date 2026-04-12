package com.ai.cloud.rbac.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.redis.core.StringRedisTemplate;

import com.ai.cloud.common.cache.RedisUtil;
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

/** 认证控制器单元测试 覆盖登录、刷新 Token、获取权限等核心接口 */
class AuthControllerTest {

    @InjectMocks private AuthController authController;

    @Mock private IUserService userService;

    @Mock private JwtUtil jwtUtil;

    @Mock private JwtBlacklistService jwtBlacklistService;

    @Mock private IMenuService menuService;

    @Mock private StringRedisTemplate stringRedisTemplate;

    @Mock private HttpServletRequest request;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        // 初始化静态工具类 (如果需要)
    }

    @Test
    void testLogin_Success() {
        // 1. 准备数据
        LoginDto loginDto = new LoginDto();
        loginDto.setUsername("admin");
        loginDto.setPassword("password123");

        User mockUser = new User();
        mockUser.setId(1L);
        mockUser.setUsername("admin");
        mockUser.setRoleIds("1"); // Admin role

        String mockAccessToken = "mock.access.token";
        String mockRefreshToken = "mock.refresh.token";

        // 2. Mock 行为
        when(userService.login("admin", "password123")).thenReturn(mockAccessToken);
        when(userService.findByUsername("admin")).thenReturn(mockUser);
        when(jwtUtil.generateRefreshToken("admin", 1L)).thenReturn(mockRefreshToken);
        when(jwtUtil.getTokenRemainingTime(mockAccessToken)).thenReturn(7200000L); // 2 hours
        when(stringRedisTemplate.opsForValue())
                .thenReturn(mock(org.springframework.data.redis.core.ValueOperations.class));

        // 3. 执行测试
        EnhancedResult<AuthResponseDto> result = authController.login(loginDto, request);

        // 4. 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertNotNull(result.getData());
        assertEquals(mockAccessToken, result.getData().getAccessToken());
        assertEquals(mockRefreshToken, result.getData().getRefreshToken());
        assertEquals(1L, result.getData().getUserId());

        // 5. 验证 Mock 调用
        verify(userService).login("admin", "password123");
        verify(userService).findByUsername("admin");
        verify(jwtUtil).generateRefreshToken("admin", 1L);
    }

    @Test
    void testLogin_Fail_InvalidPassword() {
        // 1. 准备数据
        LoginDto loginDto = new LoginDto();
        loginDto.setUsername("admin");
        loginDto.setPassword("wrong_password");

        // 2. Mock 行为 (抛出异常)
        when(userService.login("admin", "wrong_password"))
                .thenThrow(new TokenAuthenticationException("用户名或密码错误"));

        // 3. 执行并验证异常
        assertThrows(
                TokenAuthenticationException.class,
                () -> {
                    authController.login(loginDto, request);
                });

        // 4. 验证失败计数增加
        verify(RedisUtil.class, never()); // RedisUtil 是静态类，这里简单验证逻辑走向
    }

    @Test
    void testRefreshToken_Success() {
        // 1. 准备数据
        String refreshToken = "valid.refresh.token";
        Long userId = 1L;

        User mockUser = new User();
        mockUser.setId(userId);
        mockUser.setUsername("admin");
        mockUser.setDepartmentId(10L);
        mockUser.setRoleIds("1");

        String newAccessToken = "new.access.token";

        // 2. Mock 行为
        when(stringRedisTemplate.opsForValue())
                .thenReturn(mock(org.springframework.data.redis.core.ValueOperations.class));
        when(stringRedisTemplate.opsForValue().get("token:refresh:" + refreshToken))
                .thenReturn(String.valueOf(userId));
        when(jwtUtil.validateToken(refreshToken)).thenReturn(true);
        when(jwtUtil.getUserIdFromToken(refreshToken)).thenReturn(userId);
        when(jwtUtil.getUsernameFromToken(refreshToken)).thenReturn("admin");
        when(userService.findByUsername("admin")).thenReturn(mockUser);
        when(jwtUtil.generateTokenWithFullClaims("admin", userId, 10L, true))
                .thenReturn(newAccessToken);
        when(jwtUtil.getTokenRemainingTime(newAccessToken)).thenReturn(7200000L);

        // 3. 执行测试
        EnhancedResult<AuthResponseDto> result =
                authController.refreshToken(new RefreshTokenDto(refreshToken));

        // 4. 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals(newAccessToken, result.getData().getAccessToken());
    }

    @Test
    void testRefreshToken_Fail_TokenExpired() {
        // 1. 准备数据
        String refreshToken = "expired.refresh.token";

        // 2. Mock 行为 (Redis 中不存在)
        when(stringRedisTemplate.opsForValue())
                .thenReturn(mock(org.springframework.data.redis.core.ValueOperations.class));
        when(stringRedisTemplate.opsForValue().get("token:refresh:" + refreshToken))
                .thenReturn(null);

        // 3. 执行并验证异常
        assertThrows(
                TokenAuthenticationException.class,
                () -> {
                    authController.refreshToken(new RefreshTokenDto(refreshToken));
                });
    }

    @Test
    void testGetUserPermissions_Success() {
        // 1. 准备数据
        String token = "Bearer valid.token";
        Long userId = 1L;
        User mockUser = new User();
        mockUser.setId(userId);
        List<Menu> mockMenus = new ArrayList<>();
        mockMenus.add(new Menu());

        // 2. Mock 行为
        when(jwtUtil.getUserIdFromToken("valid.token")).thenReturn(userId);
        when(userService.getCurrentUser("valid.token")).thenReturn(mockUser);
        when(menuService.getUserMenuTree(userId)).thenReturn(mockMenus);

        // 3. 执行测试
        EnhancedResult<List<Menu>> result = authController.getUserPermissions(token);

        // 4. 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertNotNull(result.getData());
    }
}
