package com.ai.cloud.workflow.dao.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import com.ai.cloud.workflow.dao.entity.WfNotifyChannel;

/**
 * 通知渠道配置 Mapper
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-20
 */
@Mapper
public interface WfNotifyChannelMapper extends BaseMapper<WfNotifyChannel> {}
