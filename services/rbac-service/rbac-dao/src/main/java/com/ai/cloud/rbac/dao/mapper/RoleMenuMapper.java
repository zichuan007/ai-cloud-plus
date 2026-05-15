package com.ai.cloud.rbac.dao.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import com.ai.cloud.rbac.dao.entity.RoleMenu;

/**
 * 角色菜单关联 Mapper 接口 对应数据库表 sys_role_menu
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Mapper
public interface RoleMenuMapper extends BaseMapper<RoleMenu> {}
