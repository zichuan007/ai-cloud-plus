package com.ai.cloud.rbac.service.impl;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.ai.cloud.common.security.util.UserContextHolder;
import com.ai.cloud.rbac.api.dto.RoleDataScopeDTO;
import com.ai.cloud.rbac.dao.entity.Dept;
import com.ai.cloud.rbac.dao.entity.Role;
import com.ai.cloud.rbac.dao.mapper.DeptMapper;
import com.ai.cloud.rbac.dao.mapper.RoleDeptMapper;
import com.ai.cloud.rbac.dao.mapper.RoleMapper;
import com.ai.cloud.rbac.dao.mapper.UserMapper;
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
    private final RoleDeptMapper roleDeptMapper;
    private final DeptMapper deptMapper;
    private final UserMapper userMapper;

    @Override
    public List<Long> getRoleDeptIds(Long roleId) {
        return roleDeptMapper.selectDeptIdsByRoleId(roleId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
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
            roleDeptMapper.insertBatch(
                    dto.getRoleId(),
                    dto.getDeptIds(),
                    String.valueOf(UserContextHolder.getCurrentUserId()));
        }

        // 3. 清理受影响用户的缓存 (dataScope=3 或 5 的用户)
        invalidateUserDataScopeCache(dto.getRoleId(), dto.getDataScope());
    }

    /** 清理受影响用户的数据权限缓存 */
    private void invalidateUserDataScopeCache(Long roleId, Integer newDataScope) {
        // 查询拥有该角色的所有用户
        List<Long> userIds = userMapper.selectUserIdsByRoleId(roleId);
        if (userIds == null || userIds.isEmpty()) return;

        for (Long userId : userIds) {
            // 清理数据权限部门列表缓存
            com.ai.cloud.common.cache.RedisUtil.delete("user:data_scope:depts:" + userId);
        }
    }

    @Override
    public Integer getUserMaxDataScope(Long userId) {
        Integer dataScope = roleMapper.selectMaxDataScopeByUserId(userId);
        // 无角色或 dataScope 为 null 时，默认仅本人
        return dataScope != null ? dataScope : 4;
    }

    @Override
    public List<Long> getUserDataScopeDeptIds(Long userId, Integer dataScope) {
        if (dataScope == null) return null;

        switch (dataScope) {
            case 3: // 本部门及下级
                Long deptId = userMapper.selectById(userId).getDepartmentId();
                if (deptId == null) return null;
                return getAllChildDeptIds(deptId);
            case 5: // 自定义权限
                // 查询用户所有角色的自定义部门 ID 并集
                List<Long> roleIds = userMapper.selectRoleIdsByUserId(userId);
                if (roleIds == null || roleIds.isEmpty()) return null;
                Set<Long> allDeptIds = new HashSet<>();
                for (Long roleId : roleIds) {
                    List<Long> deptIds = roleDeptMapper.selectDeptIdsByRoleId(roleId);
                    if (deptIds != null) {
                        allDeptIds.addAll(deptIds);
                    }
                }
                return allDeptIds.isEmpty() ? null : new ArrayList<>(allDeptIds);
            default:
                return null;
        }
    }

    /** 查询指定部门的所有子部门 ID（包含自身）- 优化版：单次查询+内存构建树 */
    private List<Long> getAllChildDeptIds(Long parentDeptId) {
        // 1. 一次性加载所有有效部门到内存
        LambdaQueryWrapper<Dept> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Dept::getStatus, 1)
                .eq(Dept::getDeleteFlag, 0)
                .select(Dept::getId, Dept::getParentId);
        List<Dept> allDepts = deptMapper.selectList(wrapper);

        // 2. 在内存中构建树并收集所有子部门 ID
        Set<Long> result = new HashSet<>();
        result.add(parentDeptId);
        collectChildDeptIdsInMemory(parentDeptId, allDepts, result);
        return new ArrayList<>(result);
    }

    /** 在内存中递归收集子部门 ID */
    private void collectChildDeptIdsInMemory(
            Long parentDeptId, List<Dept> allDepts, Set<Long> result) {
        for (Dept dept : allDepts) {
            if (parentDeptId.equals(dept.getParentId())) {
                if (result.add(dept.getId())) {
                    collectChildDeptIdsInMemory(dept.getId(), allDepts, result);
                }
            }
        }
    }
}
