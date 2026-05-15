package com.ai.cloud.rbac.service;

import java.util.List;

import com.baomidou.mybatisplus.extension.service.IService;

import com.ai.cloud.rbac.api.dto.ForgotPasswordDto;
import com.ai.cloud.rbac.api.dto.UpdatePasswordDto;
import com.ai.cloud.rbac.dao.entity.User;

/**
 * 用户服务接口 定义用户管理相关的业务方法
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-17 00:00
 */
public interface IUserService extends IService<User> {

    /**
     * 根据用户名查找用户
     *
     * @param username 用户名
     * @return 用户信息
     * @author libin
     * @date 2026-04-17 00:00
     */
    User findByUsername(String username);

    /**
     * 根据用户ID获取角色编码列表
     *
     * @param userId 用户ID
     * @return 角色编码列表
     * @author libin
     * @date 2026-04-17 00:00
     */
    List<String> findRoleCodesByUserId(Long userId);

    /**
     * 根据用户ID获取权限列表
     *
     * @param userId 用户ID
     * @return 权限列表
     * @author libin
     * @date 2026-04-17 00:00
     */
    List<String> findPermissionsByUserId(Long userId);

    /**
     * 用户登录
     *
     * @param username 用户名
     * @param password 密码
     * @return 用户实体对象 (登录成功说明用户一定存在)
     * @author libin
     * @date 2026-04-17 00:00
     */
    User login(String username, String password);

    /**
     * 获取当前用户信息
     *
     * @param token JWT Token
     * @return 用户信息
     * @author libin
     * @date 2026-04-17 00:00
     */
    User getCurrentUser(String token);

    /**
     * 更新用户密码
     *
     * @param userId 用户ID
     * @param updatePasswordDto 更新密码信息
     * @return 是否成功
     * @author libin
     * @date 2026-04-17 00:00
     */
    boolean updatePassword(Long userId, UpdatePasswordDto updatePasswordDto);

    /**
     * 检查密码是否在历史记录中
     *
     * @param userId 用户ID
     * @param newPassword 新密码
     * @param historyCount 历史记录数量
     * @return 密码是否在历史记录中
     * @author libin
     * @date 2026-04-17 00:00
     */
    boolean isPasswordInHistory(Long userId, String newPassword, int historyCount);

    /**
     * 将密码添加到历史记录
     *
     * @param userId 用户ID
     * @param hashedPassword 加密后的密码
     * @return 是否成功
     * @author libin
     * @date 2026-04-17 00:00
     */
    boolean addPasswordToHistory(Long userId, String hashedPassword);

    /**
     * 加密密码 使用 BCrypt 对明文密码进行加密
     *
     * @param rawPassword 明文密码
     * @return 加密后的密码
     * @author libin
     * @date 2026-04-17 00:00
     */
    String encodePassword(String rawPassword);

    /**
     * 忘记密码重置（含验证码校验，事务保护）
     *
     * @param dto 忘记密码请求
     * @author libin
     * @date 2026-05-14 00:00
     */
    void resetPasswordWithVerification(ForgotPasswordDto dto);

    /**
     * 分配用户角色（事务保护，同步冗余字段 + 关联表）
     *
     * @param userId 用户ID
     * @param roleIds 角色ID列表
     * @author libin
     * @date 2026-05-14 00:00
     */
    void assignRoles(Long userId, List<Long> roleIds);

    /**
     * 根据角色ID列表查询用户
     *
     * @param roleIds 角色ID列表
     * @return 用户列表
     * @author libin
     * @date 2026-05-14 00:00
     */
    List<User> findUsersByRoleIds(List<Long> roleIds);

    /**
     * 查询指定用户的部门主管
     *
     * @param userId 用户ID
     * @param level 主管层级（1=直接主管，2=上上级）
     * @return 部门主管用户
     * @author libin
     * @date 2026-05-14 00:00
     */
    User findDeptLeader(Long userId, int level);
}
