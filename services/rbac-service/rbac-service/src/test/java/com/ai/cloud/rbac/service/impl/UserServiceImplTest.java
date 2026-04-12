package com.ai.cloud.rbac.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import com.fasterxml.jackson.databind.ObjectMapper;

import com.ai.cloud.common.cache.bloom.BloomFilterUtil;
import com.ai.cloud.common.security.util.JwtUtil;
import com.ai.cloud.rbac.dao.entity.User;
import com.ai.cloud.rbac.dao.mapper.UserMapper;
import com.ai.cloud.rbac.service.IPasswordHistoryService;

/** 用户服务实现类单元测试 覆盖注册、登录、密码校验等核心逻辑 */
@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @InjectMocks private UserServiceImpl userService;

    @Mock private UserMapper userMapper;

    @Mock private IPasswordHistoryService passwordHistoryService;

    @Mock private JwtUtil jwtUtil;

    @Mock private StringRedisTemplate redisTemplate;

    @Mock private BloomFilterUtil bloomFilterUtil;

    @Mock private ObjectMapper objectMapper;

    @Mock private ValueOperations<String, String> valueOperations;

    @BeforeEach
    void setUp() {
        // 初始化 Mock 行为
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
    }

    @Test
    void testLogin_Success() {
        // 1. 准备数据
        String username = "admin";
        String password = "password";
        User mockUser = new User();
        mockUser.setId(1L);
        mockUser.setUsername(username);
        mockUser.setPassword("$2a$10$hashed_password"); // BCrypt 哈希

        when(userMapper.selectByUsername(username)).thenReturn(mockUser);
        when(jwtUtil.generateTokenWithFullClaims(anyString(), anyLong(), any(), anyBoolean()))
                .thenReturn("mock.token");

        // 2. 执行测试
        String token = userService.login(username, password);

        // 3. 验证结果
        assertNotNull(token);
        assertEquals("mock.token", token);
    }

    @Test
    void testLogin_Fail_UserNotFound() {
        // 1. 准备数据
        when(userMapper.selectByUsername("unknown")).thenReturn(null);

        // 2. 执行并验证异常
        assertThrows(
                BusinessException.class,
                () -> {
                    userService.login("unknown", "password");
                });
    }
}
