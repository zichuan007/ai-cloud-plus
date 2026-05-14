package com.ai.cloud.rbac.service;

import java.util.List;

import com.baomidou.mybatisplus.extension.service.IService;

import com.ai.cloud.rbac.dao.entity.PasswordHistory;

/**
 * 密码历史记录服务接口
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
public interface IPasswordHistoryService extends IService<PasswordHistory> {

    /**
     * 根据用户ID获取最近的N条密码历史记录
     *
     * @param userId 用户ID
     * @param limit 限制数量
     * @return 密码历史记录列表
     * @author libin
     * @date 2026-04-17 00:00
     */
    List<PasswordHistory> getRecentPasswords(Long userId, int limit);

    /**
     * 添加密码到历史记录
     *
     * @param userId 用户ID
     * @param hashedPassword 加密后的密码
     * @return 添加结果
     * @author libin
     * @date 2026-04-17 00:00
     */
    boolean addPasswordToHistory(Long userId, String hashedPassword);
}
