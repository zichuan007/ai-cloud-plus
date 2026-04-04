package com.ai.cloud.rbac.service.impl;

import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.ai.cloud.rbac.dao.entity.UserRole;
import com.ai.cloud.rbac.dao.mapper.UserRoleMapper;
import com.ai.cloud.rbac.service.IUserRoleService;

import lombok.RequiredArgsConstructor;

/**
 * 用户角色关联服务实现类 提供用户角色关联CRUD等业务逻辑
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Service
@RequiredArgsConstructor
public class UserRoleServiceImpl extends ServiceImpl<UserRoleMapper, UserRole>
        implements IUserRoleService {

    private final UserRoleMapper userRoleMapper;
}
