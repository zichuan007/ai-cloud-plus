package com.ai.cloud.rbac.service.impl;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.ai.cloud.common.cache.RedisUtil;
import com.ai.cloud.common.core.enums.DataScopeEnum;
import com.ai.cloud.common.security.util.UserContextHolder;
import com.ai.cloud.rbac.api.dto.RoleDataScopeDTO;
import com.ai.cloud.rbac.common.CacheConstants;
import com.ai.cloud.rbac.dao.entity.Dept;
import com.ai.cloud.rbac.dao.entity.Role;
import com.ai.cloud.rbac.dao.mapper.DeptMapper;
import com.ai.cloud.rbac.dao.mapper.RoleDeptMapper;
import com.ai.cloud.rbac.dao.mapper.RoleMapper;
import com.ai.cloud.rbac.dao.mapper.UserMapper;
import com.ai.cloud.rbac.service.IRoleService;

import lombok.RequiredArgsConstructor;

/**
 * 角色服务实现类 (V2.0 优化版) 提供角色 CRUD 及权限关联等业务逻辑
 *
 * <p>优化点:
 *
 * <ul>
 *   <li>完善缓存清理逻辑，角色变更时批量清理用户所有相关缓存
 *   <li>增加缓存清理统计日志，便于监控
 *   <li>优化部门树查询，增加缓存
 * </ul>
 *
 * @author libin
 * @version V2.0
 * @since 2026-04-20
 */
@Service
@RequiredArgsConstructor
public class RoleServiceImpl extends ServiceImpl<RoleMapper, Role> implements IRoleService {

    private static final Logger log = LoggerFactory.getLogger(RoleServiceImpl.class);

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

        // 3. 清理受影响用户的所有相关缓存 (菜单、数据权限、用户信息)
        int clearedCount = invalidateAllUserCachesByRole(dto.getRoleId());
        log.info("角色数据权限更新完成，已清理 {} 个用户的缓存", clearedCount);
    }

    /**
     * 清理拥有指定角色的所有用户缓存 (完整清理)。
     *
     * @param roleId 角色 ID
     * @return 清理的用户数量
     */
    private int invalidateAllUserCachesByRole(Long roleId) {
        // 查询拥有该角色的所有用户
        List<Long> userIds = userMapper.selectUserIdsByRoleId(roleId);
        if (userIds == null || userIds.isEmpty()) {
            log.debug("角色 {} 没有关联用户，无需清理缓存", roleId);
            return 0;
        }

        int clearedCount = 0;
        for (Long userId : userIds) {
            // 1. 清理数据权限部门列表缓存
            RedisUtil.delete("user:data_scope:depts:" + userId);

            // 2. 清理菜单权限缓存
            RedisUtil.delete(CacheConstants.USER_MENUS_KEY + userId);

            // 3. 清理用户信息缓存
            RedisUtil.delete(CacheConstants.USER_INFO_KEY + userId);

            clearedCount++;
        }

        log.info("已清理角色 {} 的 {} 个用户缓存", roleId, clearedCount);
        return clearedCount;
    }

    /**
     * 清理指定用户的所有权限相关缓存。
     *
     * @param userId 用户 ID
     */
    public void invalidateAllUserCaches(Long userId) {
        RedisUtil.delete("user:data_scope:depts:" + userId);
        RedisUtil.delete(CacheConstants.USER_MENUS_KEY + userId);
        RedisUtil.delete(CacheConstants.USER_INFO_KEY + userId);
        log.debug("已清理用户 {} 的所有权限缓存", userId);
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

        DataScopeEnum scopeEnum = DataScopeEnum.getByCode(dataScope);
        switch (scopeEnum) {
            case DEPT_AND_CHILD:
                Long deptId = userMapper.selectById(userId).getDepartmentId();
                if (deptId == null) return null;
                return getAllChildDeptIds(deptId);
            case CUSTOM:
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
