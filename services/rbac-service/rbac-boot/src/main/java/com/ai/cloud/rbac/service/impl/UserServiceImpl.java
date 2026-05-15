package com.ai.cloud.rbac.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.ai.cloud.common.core.constants.Constants;
import com.ai.cloud.common.core.exception.BusinessException;
import com.ai.cloud.common.security.exception.TokenAuthenticationException;
import com.ai.cloud.common.security.util.JwtUtil;
import com.ai.cloud.common.util.PasswordStrengthUtil;
import com.ai.cloud.rbac.api.dto.ForgotPasswordDto;
import com.ai.cloud.rbac.api.dto.UpdatePasswordDto;
import com.ai.cloud.rbac.common.SecurityConstants;
import com.ai.cloud.rbac.dao.entity.PasswordHistory;
import com.ai.cloud.rbac.dao.entity.User;
import com.ai.cloud.rbac.dao.entity.UserRole;
import com.ai.cloud.rbac.dao.entity.VerificationCode;
import com.ai.cloud.rbac.dao.mapper.UserMapper;
import com.ai.cloud.rbac.dao.mapper.UserRoleMapper;
import com.ai.cloud.rbac.service.IPasswordHistoryService;
import com.ai.cloud.rbac.service.IUserService;
import com.ai.cloud.rbac.service.IVerificationCodeService;
import com.ai.cloud.rbac.service.PasswordService;
import com.ai.cloud.rbac.service.ThirdPartyBindService;
import com.ai.cloud.rbac.service.UserCacheService;

import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 用户服务实现类 提供用户登录、密码修改等业务逻辑
 *
 * @author libin
 * @version V2.0
 * @since 2026-04-17
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements IUserService {

    private final UserMapper userMapper;
    private final UserRoleMapper userRoleMapper;
    private final IPasswordHistoryService passwordHistoryService;
    private final IVerificationCodeService verificationCodeService;
    private final JwtUtil jwtUtil;
    private final PasswordService passwordService;
    private final UserCacheService userCacheService;
    private final ThirdPartyBindService thirdPartyBindService;

    @Value("${app.password-history.check-count:3}")
    private int passwordHistoryCheckCount;

    @Override
    public User findByUsername(String username) {
        // 委托给缓存服务处理，传入 DB 查询逻辑
        return userCacheService.getUser(username, () -> userMapper.selectByUsername(username));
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
        User user = findByUsername(username);
        if (user == null) {
            log.warn("登录失败：用户 {} 不存在", username);
            throw new TokenAuthenticationException("用户名或密码错误");
        }

        if (Constants.STATUS_DISABLED.equals(user.getStatus())) {
            log.warn("登录失败：用户 {} 账户被禁用", username);
            throw new TokenAuthenticationException("账户已被禁用");
        }

        if (!passwordService.matches(password, user.getPassword())) {
            log.warn("登录失败：用户 {} 密码错误", username);
            throw new TokenAuthenticationException("用户名或密码错误");
        }

        // 补充角色信息
        List<Long> roleIds = userMapper.selectRoleIdsByUserId(user.getId());
        if (roleIds != null && !roleIds.isEmpty()) {
            user.setRoleIds(
                    roleIds.stream()
                            .map(String::valueOf)
                            .collect(java.util.stream.Collectors.joining(",")));
        }

        // 登录成功后刷新缓存
        userCacheService.putUserCache(user);

        return user;
    }

    @Override
    public User getCurrentUser(String token) {
        Long userId = com.ai.cloud.common.security.util.UserContextHolder.getCurrentUserId();
        if (userId != null) {
            return this.getById(userId);
        }
        Claims claims = jwtUtil.parseClaims(token);
        if (claims != null) {
            Long userIdFromToken = claims.get(Constants.USER_ID_CLAIM, Long.class);
            return this.getById(userIdFromToken);
        }
        return null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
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
            // 密码修改后，清除缓存，强制下次重新加载
            userCacheService.evictUserCache(user.getUsername());
        }

        return result;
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

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resetPasswordWithVerification(ForgotPasswordDto dto) {
        VerificationCode verification =
                verificationCodeService.validateCode(
                        dto.getEmail(), "FORGOT_PASSWORD", dto.getCode());

        User user = lambdaQuery().eq(User::getEmail, dto.getEmail()).one();
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        if (isPasswordInHistory(user.getId(), dto.getNewPassword(), passwordHistoryCheckCount)) {
            throw new BusinessException("新密码不能与最近使用的" + passwordHistoryCheckCount + "个密码相同");
        }

        verificationCodeService.markAsUsed(verification.getId());

        String hashedPassword = passwordService.encode(dto.getNewPassword());
        user.setPassword(hashedPassword);
        userMapper.updateById(user);
        addPasswordToHistory(user.getId(), hashedPassword);
        userCacheService.evictUserCache(user.getUsername());

        log.info("忘记密码重置成功: email={}", dto.getEmail());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignRoles(Long userId, List<Long> roleIds) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        user.setRoleIds(
                roleIds != null && !roleIds.isEmpty()
                        ? roleIds.stream()
                                .map(String::valueOf)
                                .collect(java.util.stream.Collectors.joining(","))
                        : null);
        userMapper.updateById(user);

        userRoleMapper.deleteByUserId(userId);
        if (roleIds != null && !roleIds.isEmpty()) {
            for (Long roleId : roleIds) {
                UserRole userRole = new UserRole();
                userRole.setUserId(userId);
                userRole.setRoleId(roleId);
                userRoleMapper.insert(userRole);
            }
        }

        userCacheService.evictUserCache(user.getUsername());
        log.info("用户角色分配完成: userId={}, roleCount={}", userId, roleIds != null ? roleIds.size() : 0);
    }

    /** 核心保存逻辑 */
    private User saveUser(User user) {
        // 1. 检查用户名是否已存在
        User existingUser = userMapper.selectByUsername(user.getUsername());
        if (existingUser != null) {
            if (user.getId() == null || !user.getId().equals(existingUser.getId())) {
                throw new BusinessException("用户名已存在");
            }
        }

        // 2. 处理密码加密
        if (user.getPassword() == null || user.getPassword().isEmpty()) {
            if (user.getId() != null) {
                User oldUser = userMapper.selectById(user.getId());
                if (oldUser != null) {
                    user.setPassword(oldUser.getPassword());
                }
            } else {
                user.setPassword(passwordService.encode(SecurityConstants.DEFAULT_PASSWORD));
                log.info("用户 {} 未提供密码，使用默认初始密码", user.getUsername());
            }
        } else if (!passwordService.isEncoded(user.getPassword())) {
            user.setPassword(passwordService.encode(user.getPassword()));
        }

        // 3. 设置默认状态为启用
        if (user.getStatus() == null) {
            user.setStatus(Constants.STATUS_ENABLED);
        }

        // 4. 插入或更新数据库
        if (user.getId() == null) {
            userMapper.insert(user);
            addPasswordToHistory(user.getId(), user.getPassword());
            userCacheService.addToBloomFilter(user.getUsername());

            if (user.getPhone() != null && !user.getPhone().isEmpty()) {
                thirdPartyBindService.asyncBindThirdPartyIds(user.getId(), user.getPhone());
            }
        } else {
            userMapper.updateById(user);
            // 更新后清除缓存
            userCacheService.evictUserCache(user.getUsername());
        }

        return user;
    }

    @Override
    public boolean save(User entity) {
        try {
            saveUser(entity);
            return true;
        } catch (BusinessException e) {
            log.error("保存用户业务异常: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("保存用户系统异常", e);
            throw new BusinessException("保存用户失败", e);
        }
    }

    @Override
    public boolean updateById(User entity) {
        if (entity.getPassword() != null && !entity.getPassword().isEmpty()) {
            if (!passwordService.isEncoded(entity.getPassword())) {
                entity.setPassword(passwordService.encode(entity.getPassword()));
            }
        }
        boolean result = super.updateById(entity);
        if (result) {
            // 更新后清除缓存
            userCacheService.evictUserCache(entity.getUsername());
        }
        return result;
    }

    @Override
    public String encodePassword(String rawPassword) {
        return passwordService.encode(rawPassword);
    }

    @Override
    public List<User> findUsersByRoleIds(List<Long> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            return java.util.Collections.emptyList();
        }
        return userMapper.selectUsersByRoleIds(roleIds);
    }

    @Override
    public User findDeptLeader(Long userId, int level) {
        if (userId == null || level < 1) {
            return null;
        }
        User leader = userMapper.selectDeptLeaderByUserId(userId);
        if (leader == null || level == 1) {
            return leader;
        }
        return findDeptLeader(leader.getId(), level - 1);
    }
}
