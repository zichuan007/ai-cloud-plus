package com.ai.cloud.workflow.dao.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import com.ai.cloud.workflow.dao.entity.WfNotifyConfig;

/**
 * 通知规则配置 Mapper
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-11
 */
@Mapper
public interface WfNotifyConfigMapper extends BaseMapper<WfNotifyConfig> {}
