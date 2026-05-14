package com.ai.cloud.rbac.service.impl;

import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.ai.cloud.rbac.dao.entity.RoleMenu;
import com.ai.cloud.rbac.dao.mapper.RoleMenuMapper;
import com.ai.cloud.rbac.service.IRoleMenuService;

import lombok.RequiredArgsConstructor;

/**
 * 角色菜单关联服务实现类 提供角色菜单关联CRUD等业务逻辑
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Service
@RequiredArgsConstructor
public class RoleMenuServiceImpl extends ServiceImpl<RoleMenuMapper, RoleMenu>
        implements IRoleMenuService {

    private final RoleMenuMapper roleMenuMapper;
}
