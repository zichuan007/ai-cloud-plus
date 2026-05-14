package com.ai.cloud.rbac.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.ai.cloud.common.core.util.TreeUtil;
import com.ai.cloud.common.security.util.UserContextHolder;
import com.ai.cloud.rbac.dao.entity.Dept;
import com.ai.cloud.rbac.dao.entity.User;
import com.ai.cloud.rbac.dao.mapper.DeptMapper;
import com.ai.cloud.rbac.service.IDeptService;
import com.ai.cloud.rbac.service.IUserService;

import lombok.RequiredArgsConstructor;

/**
 * 部门服务实现类 提供部门CRUD及树形结构等业务逻辑
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Service
@RequiredArgsConstructor
public class DeptServiceImpl extends ServiceImpl<DeptMapper, Dept> implements IDeptService {

    private final DeptMapper deptMapper;
    private final IUserService userService;

    @Override
    public List<Dept> getDeptTreeByCurrentUser() {
        // 1. 从当前用户上下文获取用户ID
        Long userId = UserContextHolder.getCurrentUserId();
        if (userId == null) {
            return new ArrayList<>();
        }

        // 2. 获取用户信息
        User user = userService.getById(userId);
        if (user == null || user.getDepartmentId() == null) {
            return new ArrayList<>();
        }

        // 3. 获取所有部门
        List<Dept> allDepts = this.list();

        // 4. 构建部门树：直接将用户所在部门视为根节点，TreeUtil 会自动挂载其所有子部门
        // 消除原有的手写递归 getDeptAndChildren 方法，统一使用 TreeUtil
        return TreeUtil.buildTree(
                allDepts,
                Dept::getId,
                Dept::getParentId,
                id -> user.getDepartmentId().equals(id), // 动态指定用户所在部门为树根
                Dept::setChildren);
    }
}
