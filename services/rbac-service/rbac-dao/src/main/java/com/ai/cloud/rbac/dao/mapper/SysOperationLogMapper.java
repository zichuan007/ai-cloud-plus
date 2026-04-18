package com.ai.cloud.rbac.dao.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import com.ai.cloud.rbac.dao.entity.SysOperationLog;

/**
 * 系统操作日志 Mapper 接口
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-17
 */
@Mapper
public interface SysOperationLogMapper extends BaseMapper<SysOperationLog> {}
