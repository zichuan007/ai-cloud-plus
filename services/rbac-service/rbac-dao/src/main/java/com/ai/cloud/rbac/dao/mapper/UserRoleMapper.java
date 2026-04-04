package com.ai.cloud.rbac.dao.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import com.ai.cloud.rbac.dao.entity.UserRole;

/**
 * 用户角色关联Mapper接口 对应数据库表 tb_user_role
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Mapper
public interface UserRoleMapper extends BaseMapper<UserRole> {}
