package com.ai.cloud.rbac.service.impl;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.ai.cloud.rbac.dao.entity.PasswordHistory;
import com.ai.cloud.rbac.dao.mapper.PasswordHistoryMapper;
import com.ai.cloud.rbac.service.IPasswordHistoryService;

import lombok.RequiredArgsConstructor;

/**
 * 密码历史服务实现类 提供密码历史记录及密码重复校验等业务逻辑
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Service
@RequiredArgsConstructor
public class PasswordHistoryServiceImpl extends ServiceImpl<PasswordHistoryMapper, PasswordHistory>
        implements IPasswordHistoryService {

    private final PasswordHistoryMapper passwordHistoryMapper;

    @Value("${app.password-history.max-count:5}")
    private int maxPasswordHistoryCount;

    @Override
    public List<PasswordHistory> getRecentPasswords(Long userId, int limit) {
        return passwordHistoryMapper.selectRecentByUserId(
                userId, Math.min(limit, maxPasswordHistoryCount));
    }

    @Override
    public boolean addPasswordToHistory(Long userId, String hashedPassword) {
        // 检查是否超出最大历史记录数，如果是则删除最旧的记录
        List<PasswordHistory> histories = getRecentPasswords(userId, maxPasswordHistoryCount);
        if (histories.size() >= maxPasswordHistoryCount) {
            // 删除最旧的历史记录
            PasswordHistory oldest = histories.get(histories.size() - 1); // 最后一个是时间最早的
            passwordHistoryMapper.deleteById(oldest.getId());
        }

        // 添加新的密码历史记录
        PasswordHistory history = new PasswordHistory();
        history.setUserId(userId);
        history.setPassword(hashedPassword);
        history.setCreateTime(LocalDateTime.now());

        return passwordHistoryMapper.insert(history) > 0;
    }
}
