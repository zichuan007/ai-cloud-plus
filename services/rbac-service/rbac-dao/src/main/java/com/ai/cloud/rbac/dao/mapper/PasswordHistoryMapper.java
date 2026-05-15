package com.ai.cloud.rbac.dao.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import com.ai.cloud.rbac.dao.entity.PasswordHistory;

/**
 * 密码历史 Mapper 接口 对应数据库表 sys_password_history
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Mapper
public interface PasswordHistoryMapper extends BaseMapper<PasswordHistory> {
    /** 根据用户ID获取最近的N条密码历史记录 */
    List<PasswordHistory> selectRecentByUserId(
            @Param("userId") Long userId, @Param("limit") int limit);
}
