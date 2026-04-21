package com.ai.cloud.rbac.dao.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import com.ai.cloud.rbac.dao.entity.SysNotifyChannel;

/**
 * 通知渠道配置 Mapper (RBAC 系统库)
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-20
 */
@Mapper
public interface SysNotifyChannelMapper extends BaseMapper<SysNotifyChannel> {}
