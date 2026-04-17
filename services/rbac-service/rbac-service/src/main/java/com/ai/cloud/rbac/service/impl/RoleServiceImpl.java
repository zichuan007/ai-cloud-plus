package com.ai.cloud.rbac.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.ai.cloud.rbac.api.dto.RoleDataScopeDTO;
import com.ai.cloud.rbac.dao.entity.Role;
import com.ai.cloud.rbac.dao.mapper.RoleDeptMapper;
import com.ai.cloud.rbac.dao.mapper.RoleMapper;
import com.ai.cloud.rbac.service.IRoleService;

import com.ai.cloud.common.security.util.UserContextHolder;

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
    private final RoleDeptMapper roleDeptMapper;

    @Override
    public List<Long> getRoleDeptIds(Long roleId) {
        return roleDeptMapper.selectDeptIdsByRoleId(roleId);
    }

    @Override
    @Transactional
    public void updateRoleDataScope(RoleDataScopeDTO dto) {
        // 1. 更新角色表的 data_scope 字段
        Role role = new Role();
        role.setId(dto.getRoleId());
        role.setDataScope(dto.getDataScope());
        updateById(role);

        // 2. 处理自定义部门关联
        // 先删除旧的关联
        roleDeptMapper.deleteByRoleId(dto.getRoleId());

        // 如果是自定义模式，插入新的关联
        if (dto.getDataScope() == 5 && dto.getDeptIds() != null && !dto.getDeptIds().isEmpty()) {
            roleDeptMapper.insertBatch(dto.getRoleId(), dto.getDeptIds(), String.valueOf(UserContextHolder.getCurrentUserId()));
        }
    }
}
