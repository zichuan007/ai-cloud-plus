package com.ai.cloud.workflow.dao.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import com.ai.cloud.workflow.dao.entity.WfProcessInstance;

/**
 * 流程实例业务视图 Mapper 接口
 *
 * @author libin
 * @version V2.0.0
 * @since 2026-05-03
 */
@Mapper
public interface WfProcessInstanceMapper extends BaseMapper<WfProcessInstance> {}
