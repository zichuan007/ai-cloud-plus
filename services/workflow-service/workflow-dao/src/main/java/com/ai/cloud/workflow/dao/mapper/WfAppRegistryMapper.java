package com.ai.cloud.workflow.dao.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import com.ai.cloud.workflow.dao.entity.WfAppRegistry;

/**
 * 接入应用注册表 Mapper 接口
 *
 * @author libin
 * @version V2.1.0
 * @since 2026-05-04
 */
@Mapper
public interface WfAppRegistryMapper extends BaseMapper<WfAppRegistry> {}
