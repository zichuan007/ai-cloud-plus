package com.ai.cloud.rbac.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.ai.cloud.common.core.constants.Constants;
import com.ai.cloud.common.core.exception.BusinessException;
import com.ai.cloud.common.security.exception.TokenAuthenticationException;
import com.ai.cloud.common.security.util.JwtUtil;
import com.ai.cloud.common.util.PasswordStrengthUtil;
import com.ai.cloud.rbac.api.dto.RegisterDto;
import com.ai.cloud.rbac.api.dto.UpdatePasswordDto;
import com.ai.cloud.rbac.dao.entity.PasswordHistory;
import com.ai.cloud.rbac.dao.entity.User;
import com.ai.cloud.rbac.dao.mapper.UserMapper;
import com.ai.cloud.rbac.service.IPasswordHistoryService;
import com.ai.cloud.rbac.service.IUserService;

import cn.hutool.crypto.digest.BCrypt;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 用户服务实现类 提供用户注册、登录、密码修改等业务逻辑
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Service
@Primary
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@Slf4j
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements IUserService {

    private final UserMapper userMapper;
    private final IPasswordHistoryService passwordHistoryService;
    private final JwtUtil jwtUtil;

    @Value("${app.password-history.check-count:3}")
    private int passwordHistoryCheckCount;

    @Value("${app.password-history.max-count:5}")
    private int maxPasswordHistoryCount;

    /** 加载用户详情（实现 UserDetailsService 接口） */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        User user = findByUsername(username);
        if (user == null) {
            throw new UsernameNotFoundException("User not found: " + username);
        }

        // 获取用户权限
        List<String> permissions = findPermissionsByUserId(user.getId());
        List<SimpleGrantedAuthority> authorities =
                permissions.stream()
                        .map(permission -> new SimpleGrantedAuthority(permission))
                        .collect(Collectors.toList());

        // 构建 Spring Security 的 UserDetails 对象
        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getUsername())
                .password(user.getPassword())
                .authorities(authorities)
                .accountExpired(false) // 账户未过期
                .accountLocked(false) // 账户未锁定
                .credentialsExpired(false) // 凭证未过期
                .disabled(user.getStatus() != 1) // 如果状态不是1（启用），则禁用账户
                .build();
    }

    @Override
    public User findByUsername(String username) {

        return userMapper.selectByUsername(username);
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
    public String login(String username, String password) {

        User user = userMapper.selectByUsername(username);
        if (user == null) {
            // 用户不存在，为了安全起见，统一返回相同的错误消息
            log.warn("登录失败：用户 {} 不存在", username);
            throw new TokenAuthenticationException("用户名或密码错误");
        }

        if (!BCrypt.checkpw(password, user.getPassword())) {
            log.warn("登录失败：用户 {} 密码错误", username);
            throw new TokenAuthenticationException("用户名或密码错误");
        }

        // 检查用户状态
        if (user.getStatus() == 0) {
            log.warn("登录失败：用户 {} 账户被禁用", username);
            throw new TokenAuthenticationException("账户已被禁用");
        }

        // 生成JWT token
        return generateToken(user);
    }

    @Override
    public User getCurrentUser(String token) {
        // 实际实现中需要解析JWT token获取用户信息
        // 这里只是示例，实际应从token中解析用户ID并查询用户信息
        Long userId = getUserIdFromToken(token);
        return this.getById(userId);
    }

    /**
     * 生成JWT token
     *
     * @param user 用户信息
     * @return token
     */
    private String generateToken(User user) {
        // 使用JWT工具类生成token，并包含用户ID等信息
        return jwtUtil.generateTokenWithClaims(user.getUsername(), user.getId());
    }

    /**
     * 从token中解析用户ID
     *
     * @param token token
     * @return 用户ID
     */
    private Long getUserIdFromToken(String token) {
        // 解析JWT token获取用户ID
        Claims claims = jwtUtil.parseClaims(token);
        if (claims != null) {
            return claims.get(Constants.USER_ID_CLAIM, Long.class);
        }
        return null;
    }

    @Override
    public User register(RegisterDto registerDto) {
        // 检查用户名是否已存在
        User existingUser = userMapper.selectByUsername(registerDto.getUsername());
        if (existingUser != null) {
            throw new BusinessException("用户名已存在");
        }

        // 验证密码复杂度
        if (!isValidPassword(registerDto.getPassword())) {
            throw new BusinessException("密码必须包含大小写字母、数字和特殊字符，且长度不少于8位");
        }

        // 创建新用户
        User user = new User();
        user.setUsername(registerDto.getUsername());
        user.setNickname(registerDto.getNickname());
        user.setEmail(registerDto.getEmail());
        user.setPhone(registerDto.getPhone());
        String plainPassword = registerDto.getPassword(); // 临时变量用于密码加密
        String hashedPassword = BCrypt.hashpw(plainPassword, BCrypt.gensalt()); // 存储加密密码
        user.setPassword(hashedPassword);
        user.setStatus(1); // 默认启用

        userMapper.insert(user);

        // 将初始密码添加到历史记录
        addPasswordToHistory(user.getId(), hashedPassword);

        return user;
    }

    @Override
    public boolean updatePassword(Long userId, UpdatePasswordDto updatePasswordDto) {
        // 验证输入参数
        if (!updatePasswordDto.getNewPassword().equals(updatePasswordDto.getConfirmPassword())) {
            throw new BusinessException("新密码与确认密码不一致");
        }

        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 验证旧密码
        if (!BCrypt.checkpw(updatePasswordDto.getOldPassword(), user.getPassword())) {
            throw new BusinessException("原密码不正确");
        }

        String newPassword = updatePasswordDto.getNewPassword();

        // 验证密码复杂度
        if (!isValidPassword(newPassword)) {
            throw new BusinessException("密码必须包含大小写字母、数字和特殊字符，且长度不少于8位");
        }

        // 检查新密码是否与历史密码相同
        if (isPasswordInHistory(userId, newPassword, passwordHistoryCheckCount)) {
            throw new BusinessException("新密码不能与最近使用的" + passwordHistoryCheckCount + "个密码相同");
        }

        // 更新密码
        String hashedPassword = BCrypt.hashpw(newPassword, BCrypt.gensalt());
        user.setPassword(hashedPassword);

        boolean result = userMapper.updateById(user) > 0;

        if (result) {
            // 将新密码添加到历史记录
            addPasswordToHistory(userId, hashedPassword);
        }

        return result;
    }

    /** 验证密码复杂度 */
    private boolean isValidPassword(String password) {

        return PasswordStrengthUtil.isValidPassword(password);
    }

    @Override
    public boolean isTokenValidForRefresh(String token) {
        // 检查令牌是否有效且即将过期
        if (!jwtUtil.validateToken(token)) {
            return false;
        }

        // 使用JWT工具类检查令牌是否即将过期
        return jwtUtil.isTokenExpiringSoon(token);
    }

    @Override
    public String refreshToken(String token) {
        // 解析当前令牌获取用户信息
        Claims claims = jwtUtil.parseClaims(token);
        if (claims == null || claims.getSubject() == null) {
            throw new BusinessException("无效的令牌");
        }

        String username = claims.getSubject();
        Long userId = claims.get(Constants.USER_ID_CLAIM, Long.class);

        if (userId == null) {
            // 从数据库查找用户ID
            User user = findByUsername(username);
            if (user != null) {
                userId = user.getId();
            }
        }

        if (username != null && userId != null) {
            // 生成新令牌
            return jwtUtil.generateTokenWithClaims(username, userId);
        }

        throw new BusinessException("无法刷新令牌：用户信息缺失");
    }

    @Override
    public boolean isPasswordInHistory(Long userId, String newPassword, int historyCount) {

        List<PasswordHistory> histories =
                passwordHistoryService.getRecentPasswords(userId, historyCount);

        for (PasswordHistory history : histories) {
            if (BCrypt.checkpw(newPassword, history.getPassword())) {
                return true; // 密码与历史记录中的某个密码相同
            }
        }
        return false;
    }

    @Override
    public boolean addPasswordToHistory(Long userId, String hashedPassword) {

        return passwordHistoryService.addPasswordToHistory(userId, hashedPassword);
    }

    /** 重写save方法，委托给createUser方法处理 */
    @Override
    public boolean save(User entity) {

        try {
            User savedUser = createUser(entity);
            return savedUser != null;
        } catch (Exception e) {
            log.error("保存用户失败", e);
            return false;
        }
    }

    /** 重写updateById方法，处理密码字段更新 */
    @Override
    public boolean updateById(User entity) {
        // 如果更新密码字段且密码不为null，则加密密码
        if (entity.getPassword() != null) {
            if (!entity.getPassword().isEmpty()) {
                String hashedPassword = BCrypt.hashpw(entity.getPassword(), BCrypt.gensalt());
                entity.setPassword(hashedPassword);
            }
        }

        return super.updateById(entity);
    }

    /** 创建用户，处理必要字段的默认值设置 */
    public User createUser(User user) {
        // 检查用户名是否已存在
        User existingUser = userMapper.selectByUsername(user.getUsername());
        if (existingUser != null) {
            throw new BusinessException("用户名已存在");
        }

        // 如果密码为空，设置默认密码并加密
        if (user.getPassword() == null || user.getPassword().isEmpty()) {
            String defaultPassword = "123456";
            String hashedPassword = BCrypt.hashpw(defaultPassword, BCrypt.gensalt());
            user.setPassword(hashedPassword);
            log.info("用户 {} 未提供密码，使用默认密码 '123456'", user.getUsername());
        } else {
            // 如果提供了密码，则加密它
            String hashedPassword = BCrypt.hashpw(user.getPassword(), BCrypt.gensalt());
            user.setPassword(hashedPassword);
        }

        // 设置默认状态为启用
        if (user.getStatus() == null) {
            user.setStatus(1);
        }

        // 插入用户
        userMapper.insert(user);

        // 将初始密码添加到历史记录
        addPasswordToHistory(user.getId(), user.getPassword());

        return user;
    }

    @Override
    public String encodePassword(String rawPassword) {
        return BCrypt.hashpw(rawPassword, BCrypt.gensalt());
    }
}
