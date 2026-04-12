package com.ai.cloud.rbac.service.impl;

import java.util.List;
import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.ai.cloud.common.cache.bloom.BloomFilterUtil;
import com.ai.cloud.common.core.constants.Constants;
import com.ai.cloud.common.core.exception.BusinessException;
import com.ai.cloud.common.security.exception.TokenAuthenticationException;
import com.ai.cloud.common.security.util.JwtUtil;
import com.ai.cloud.common.util.PasswordStrengthUtil;
import com.ai.cloud.rbac.api.dto.UpdatePasswordDto;
import com.ai.cloud.rbac.common.CacheConstants;
import com.ai.cloud.rbac.dao.entity.PasswordHistory;
import com.ai.cloud.rbac.dao.entity.User;
import com.ai.cloud.rbac.dao.mapper.UserMapper;
import com.ai.cloud.rbac.service.IPasswordHistoryService;
import com.ai.cloud.rbac.service.IUserService;
import com.ai.cloud.rbac.service.PasswordService;

import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 用户服务实现类 提供用户登录、密码修改等业务逻辑
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Service
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@Slf4j
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements IUserService {

    private final UserMapper userMapper;
    private final IPasswordHistoryService passwordHistoryService;
    private final JwtUtil jwtUtil;
    private final StringRedisTemplate redisTemplate;
    private final BloomFilterUtil bloomFilterUtil;
    private final ObjectMapper objectMapper;
    private final PasswordService passwordService;

    // 缓存键前缀已迁移至 CacheConstants

    @Value("${app.password-history.check-count:3}")
    private int passwordHistoryCheckCount;

    @Value("${app.password-history.max-count:5}")
    private int maxPasswordHistoryCount;

    @Override
    public User findByUsername(String username) {
        String cacheKey = CacheConstants.USER_INFO_KEY + username;

        // 1. 查缓存
        try {
            String cachedJson = redisTemplate.opsForValue().get(cacheKey);
            if (cachedJson != null) {
                if ("NULL".equals(cachedJson)) {
                    return null;
                }
                return objectMapper.readValue(cachedJson, User.class);
            }
        } catch (Exception e) {
            log.warn("Redis 缓存读取失败: {}", e.getMessage());
        }

        // 2. 查布隆过滤器
        if (!bloomFilterUtil.mightContain(CacheConstants.USER_BLOOM_FILTER, username, 100000)) {
            log.debug("布隆过滤器拦截: username={}", username);
            return null;
        }

        // 3. 查 DB
        User user = userMapper.selectByUsername(username);

        // 4. 回填缓存和布隆过滤器
        try {
            if (user != null) {
                redisTemplate
                        .opsForValue()
                        .set(cacheKey, objectMapper.writeValueAsString(user), 2, TimeUnit.HOURS);
                bloomFilterUtil.add(CacheConstants.USER_BLOOM_FILTER, username, 100000);
            } else {
                redisTemplate.opsForValue().set(cacheKey, "NULL", 5, TimeUnit.MINUTES);
            }
        } catch (Exception e) {
            log.warn("Redis 缓存写入失败: {}", e.getMessage());
        }

        return user;
    }

    @Override
    public List<String> findRoleCodesByUserId(Long userId) {
        return userMapper.selectRoleCodesByUserId(userId);
    }

    @Override
    public List<String> findPermissionsByUserId(Long userId) {
        return userMapper.selectPermissionsByUserId(userId);
    }

    @Override
    public User login(String username, String password) {
        User user = userMapper.selectByUsername(username);
        if (user == null) {
            log.warn("登录失败：用户 {} 不存在", username);
            throw new TokenAuthenticationException("用户名或密码错误");
        }

        if (!passwordService.matches(password, user.getPassword())) {
            log.warn("登录失败：用户 {} 密码错误", username);
            throw new TokenAuthenticationException("用户名或密码错误");
        }

        if (user.getStatus() == 0) {
            log.warn("登录失败：用户 {} 账户被禁用", username);
            throw new TokenAuthenticationException("账户已被禁用");
        }

        // 补充角色信息 (用于生成 Token 和响应)
        List<Long> roleIds = userMapper.selectRoleIdsByUserId(user.getId());
        if (roleIds != null && !roleIds.isEmpty()) {
            user.setRoleIds(
                    roleIds.stream()
                            .map(String::valueOf)
                            .collect(java.util.stream.Collectors.joining(",")));
        }

        // 登录成功后，顺手将用户加入布隆过滤器和缓存 (防御性编程)
        try {
            bloomFilterUtil.add(CacheConstants.USER_BLOOM_FILTER, username, 100000);
            String cacheKey = CacheConstants.USER_INFO_KEY + username;
            redisTemplate
                    .opsForValue()
                    .set(cacheKey, objectMapper.writeValueAsString(user), 2, TimeUnit.HOURS);
        } catch (Exception e) {
            log.warn("登录时同步缓存/布隆过滤器失败: {}", e.getMessage());
        }

        return user;
    }

    @Override
    public User getCurrentUser(String token) {
        Long userId = getUserIdFromToken(token);
        return this.getById(userId);
    }

    private String generateToken(User user) {
        boolean isAdmin = user.getRoleIds() != null && user.getRoleIds().contains("1");
        return jwtUtil.generateTokenWithFullClaims(
                user.getUsername(), user.getId(), user.getDepartmentId(), isAdmin);
    }

    private Long getUserIdFromToken(String token) {
        Claims claims = jwtUtil.parseClaims(token);
        if (claims != null) {
            return claims.get(Constants.USER_ID_CLAIM, Long.class);
        }
        return null;
    }

    @Override
    public boolean updatePassword(Long userId, UpdatePasswordDto updatePasswordDto) {
        if (!updatePasswordDto.getNewPassword().equals(updatePasswordDto.getConfirmPassword())) {
            throw new BusinessException("新密码与确认密码不一致");
        }

        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        if (!passwordService.matches(updatePasswordDto.getOldPassword(), user.getPassword())) {
            throw new BusinessException("原密码不正确");
        }

        String newPassword = updatePasswordDto.getNewPassword();
        if (!PasswordStrengthUtil.isValidPassword(newPassword)) {
            throw new BusinessException("密码必须包含大小写字母、数字和特殊字符，且长度不少于8位");
        }

        if (isPasswordInHistory(userId, newPassword, passwordHistoryCheckCount)) {
            throw new BusinessException("新密码不能与最近使用的" + passwordHistoryCheckCount + "个密码相同");
        }

        String hashedPassword = passwordService.encode(newPassword);
        user.setPassword(hashedPassword);

        boolean result = userMapper.updateById(user) > 0;
        if (result) {
            addPasswordToHistory(userId, hashedPassword);
        }

        return result;
    }

    @Override
    public boolean isTokenValidForRefresh(String token) {
        if (!jwtUtil.validateToken(token)) {
            return false;
        }
        return jwtUtil.isTokenExpiringSoon(token);
    }

    @Override
    public String refreshToken(String token) {
        Claims claims = jwtUtil.parseClaims(token);
        if (claims == null || claims.getSubject() == null) {
            throw new BusinessException("无效的令牌");
        }

        String username = claims.getSubject();
        Long userId = claims.get(Constants.USER_ID_CLAIM, Long.class);

        if (userId == null) {
            User user = findByUsername(username);
            if (user != null) {
                userId = user.getId();
            }
        }

        if (username != null && userId != null) {
            return jwtUtil.generateTokenWithClaims(username, userId);
        }

        throw new BusinessException("无法刷新令牌：用户信息缺失");
    }

    @Override
    public boolean isPasswordInHistory(Long userId, String newPassword, int historyCount) {
        List<PasswordHistory> histories =
                passwordHistoryService.getRecentPasswords(userId, historyCount);

        for (PasswordHistory history : histories) {
            if (passwordService.matches(newPassword, history.getPassword())) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean addPasswordToHistory(Long userId, String hashedPassword) {
        return passwordHistoryService.addPasswordToHistory(userId, hashedPassword);
    }

    /** 核心保存逻辑 (合并了 createUser 和 save 的重复部分) */
    private User saveUser(User user) {
        // 1. 检查用户名是否已存在
        // 逻辑：如果是新增 (id==null) 或者 修改了用户名 (username 变了)，都需要检查
        User existingUser = userMapper.selectByUsername(user.getUsername());
        if (existingUser != null) {
            // 如果是更新操作，且查到的用户就是自己，则允许通过
            if (user.getId() == null || !user.getId().equals(existingUser.getId())) {
                throw new BusinessException("用户名已存在");
            }
        }

        // 2. 处理密码加密
        if (user.getPassword() == null || user.getPassword().isEmpty()) {
            // 如果是更新且没传密码，保留原密码 (不覆盖)
            if (user.getId() != null) {
                User oldUser = userMapper.selectById(user.getId());
                if (oldUser != null) {
                    user.setPassword(oldUser.getPassword());
                }
            } else {
                // 新增时没密码，使用默认密码
                user.setPassword(passwordService.encode("Aa123456!"));
                log.info("用户 {} 未提供密码，使用默认初始密码", user.getUsername());
            }
        } else if (!passwordService.isEncoded(user.getPassword())) {
            // 如果传入的是明文，加密它
            user.setPassword(passwordService.encode(user.getPassword()));
        }

        // 3. 设置默认状态为启用
        if (user.getStatus() == null) {
            user.setStatus(1);
        }

        // 4. 插入或更新数据库
        if (user.getId() == null) {
            userMapper.insert(user);
            // 将初始密码添加到历史记录
            addPasswordToHistory(user.getId(), user.getPassword());
            // 新增：将新注册用户加入布隆过滤器
            bloomFilterUtil.add(CacheConstants.USER_BLOOM_FILTER, user.getUsername(), 100000);
        } else {
            userMapper.updateById(user);
        }

        return user;
    }

    /** 重写save方法，委托给 saveUser 方法处理 */
    @Override
    public boolean save(User entity) {
        try {
            saveUser(entity);
            return true;
        } catch (Exception e) {
            log.error("保存用户失败", e);
            return false;
        }
    }

    /** 重写updateById方法，处理密码字段更新 */
    @Override
    public boolean updateById(User entity) {
        if (entity.getPassword() != null && !entity.getPassword().isEmpty()) {
            if (!passwordService.isEncoded(entity.getPassword())) {
                entity.setPassword(passwordService.encode(entity.getPassword()));
            }
        }
        return super.updateById(entity);
    }

    @Override
    public String encodePassword(String rawPassword) {
        return passwordService.encode(rawPassword);
    }
}
