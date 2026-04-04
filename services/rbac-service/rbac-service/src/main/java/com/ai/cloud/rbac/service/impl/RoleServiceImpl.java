package com.ai.cloud.rbac.service.impl;

import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.ai.cloud.rbac.dao.entity.Role;
import com.ai.cloud.rbac.dao.mapper.RoleMapper;
import com.ai.cloud.rbac.service.IRoleService;

import lombok.RequiredArgsConstructor;

/**
 * 角色服务实现类 提供角色CRUD及权限关联等业务逻辑
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Service
@RequiredArgsConstructor
public class RoleServiceImpl extends ServiceImpl<RoleMapper, Role> implements IRoleService {

    private final RoleMapper roleMapper;
}
