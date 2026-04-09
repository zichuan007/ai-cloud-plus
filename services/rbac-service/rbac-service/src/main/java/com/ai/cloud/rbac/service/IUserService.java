package com.ai.cloud.rbac.service;

import java.util.List;

import org.springframework.security.core.userdetails.UserDetailsService;

import com.baomidou.mybatisplus.extension.service.IService;

import com.ai.cloud.rbac.api.dto.RegisterDto;
import com.ai.cloud.rbac.api.dto.UpdatePasswordDto;
import com.ai.cloud.rbac.dao.entity.User;

/**
 * 用户服务接口 定义用户管理相关的业务方法
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
public interface IUserService extends IService<User>, UserDetailsService {

    /**
     * 根据用户名查找用户
     *
     * @param username 用户名
     * @return 用户信息
     */
    User findByUsername(String username);

    /**
     * 根据用户ID获取角色编码列表
     *
     * @param userId 用户ID
     * @return 角色编码列表
     */
    List<String> findRoleCodesByUserId(Long userId);

    /**
     * 根据用户ID获取权限列表
     *
     * @param userId 用户ID
     * @return 权限列表
     */
    List<String> findPermissionsByUserId(Long userId);

    /**
     * 用户登录
     *
     * @param username 用户名
     * @param password 密码
     * @return JWT Token
     */
    String login(String username, String password);

    /**
     * 获取当前用户信息
     *
     * @param token JWT Token
     * @return 用户信息
     */
    User getCurrentUser(String token);

    /**
     * 用户注册
     *
     * @param registerDto 注册信息
     * @return 创建的用户
     */
    User register(RegisterDto registerDto);

    /**
     * 更新用户密码
     *
     * @param userId 用户ID
     * @param updatePasswordDto 更新密码信息
     * @return 是否成功
     */
    boolean updatePassword(Long userId, UpdatePasswordDto updatePasswordDto);

    /**
     * 检查令牌是否可以刷新
     *
     * @param token 令牌
     * @return 是否可以刷新
     */
    boolean isTokenValidForRefresh(String token);

    /**
     * 刷新令牌
     *
     * @param token 原始令牌
     * @return 新令牌
     */
    String refreshToken(String token);

    /**
     * 检查密码是否在历史记录中
     *
     * @param userId 用户ID
     * @param newPassword 新密码
     * @param historyCount 历史记录数量
     * @return 密码是否在历史记录中
     */
    boolean isPasswordInHistory(Long userId, String newPassword, int historyCount);

    /**
     * 将密码添加到历史记录
     *
     * @param userId 用户ID
     * @param hashedPassword 加密后的密码
     * @return 是否成功
     */
    boolean addPasswordToHistory(Long userId, String hashedPassword);

    /**
     * 加密密码 使用 BCrypt 对明文密码进行加密
     *
     * @param rawPassword 明文密码
     * @return 加密后的密码
     */
    String encodePassword(String rawPassword);
}
