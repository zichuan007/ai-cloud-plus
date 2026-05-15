package com.ai.cloud.rbac.dao.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import com.ai.cloud.rbac.dao.entity.Dept;

/**
 * 部门 Mapper 接口 对应数据库表 sys_department
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Mapper
public interface DeptMapper extends BaseMapper<Dept> {}
