package com.ai.cloud.rbac.controller;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.ai.cloud.common.core.controller.BaseController;
import com.ai.cloud.common.core.response.EnhancedResult;
import com.ai.cloud.rbac.api.dto.RoleDataScopeDTO;
import com.ai.cloud.rbac.dao.entity.Role;
import com.ai.cloud.rbac.dao.entity.RoleMenu;
import com.ai.cloud.rbac.dao.entity.User;
import com.ai.cloud.rbac.service.IRoleMenuService;
import com.ai.cloud.rbac.service.IRoleService;
import com.ai.cloud.rbac.service.IUserService;

import lombok.RequiredArgsConstructor;

/**
 * 角色控制器 提供角色CRUD及权限分配等API接口
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@RestController
@RequestMapping("/roles")
@RequiredArgsConstructor
public class RoleController extends BaseController {

    private final IRoleService roleService;
    private final IUserService userService;
    private final IRoleMenuService roleMenuService;

    /** 分页查询角色列表 */
    @GetMapping("/page")
    public EnhancedResult<List<Role>> getRoleList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String roleName,
            @RequestParam(required = false) String roleCode,
            @RequestParam(required = false) Integer status) {
        // 创建分页对象
        Page<Role> pageObj = new Page<>(page, pageSize);

        // 构建查询条件
        QueryWrapper<Role> wrapper = new QueryWrapper<>();
        if (roleName != null && !roleName.isEmpty()) {
            wrapper.like("role_name", roleName);
        }
        if (roleCode != null && !roleCode.isEmpty()) {
            wrapper.eq("role_code", roleCode);
        }
        if (status != null) {
            wrapper.eq("status", status);
        }

        IPage<Role> result = roleService.page(pageObj, wrapper);

        return EnhancedResult.successPage(
                result.getRecords(),
                result.getTotal(),
                (int) result.getSize(),
                (int) result.getCurrent());
    }

    /** 查询角色详情 */
    @GetMapping("/{id}")
    public EnhancedResult<Map<String, Object>> getRoleById(@PathVariable Long id) {

        Role role = roleService.getById(id);
        if (role == null) {
            return EnhancedResult.notFound("角色不存在");
        }

        // 组装返回数据，包含 deptIds
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("role", role);

        // 如果是自定义数据权限，查询关联的部门 ID
        if (role.getDataScope() != null && role.getDataScope() == 5) {
            result.put("deptIds", roleService.getRoleDeptIds(id));
        } else {
            result.put("deptIds", new java.util.ArrayList<>());
        }

        return EnhancedResult.success(result);
    }

    /** 修改角色数据权限范围 */
    @PutMapping("/dataScope")
    public EnhancedResult<String> updateDataScope(@RequestBody RoleDataScopeDTO dto) {
        roleService.updateRoleDataScope(dto);
        return EnhancedResult.success("数据权限修改成功");
    }

    /** 新增角色 */
    @PostMapping
    public EnhancedResult<String> addRole(@RequestBody Role role) {

        boolean result = roleService.save(role);
        if (result) {
            return EnhancedResult.success("新增角色成功");
        } else {
            return EnhancedResult.error("新增角色失败");
        }
    }

    /** 修改角色 */
    @PutMapping("/{id}")
    public EnhancedResult<String> updateRole(@PathVariable Long id, @RequestBody Role role) {

        role.setId(id);
        boolean result = roleService.updateById(role);
        if (result) {
            return EnhancedResult.success("修改角色成功");
        } else {
            return EnhancedResult.error("修改角色失败");
        }
    }

    /** 删除角色 */
    @DeleteMapping("/{id}")
    public EnhancedResult<String> deleteRole(@PathVariable Long id) {

        boolean result = roleService.removeById(id);
        if (result) {
            return EnhancedResult.success("删除角色成功");
        } else {
            return EnhancedResult.error("删除角色失败");
        }
    }

    /** 批量删除角色 */
    @PostMapping("/batch-delete")
    public EnhancedResult<String> batchDeleteRoles(@RequestBody List<Long> ids) {

        boolean result = roleService.removeBatchByIds(ids);
        if (result) {
            return EnhancedResult.success("批量删除角色成功");
        } else {
            return EnhancedResult.error("批量删除角色失败");
        }
    }

    /** 分配角色权限 */
    @PutMapping("/{id}/permissions")
    public EnhancedResult<String> assignRolePermissions(
            @PathVariable Long id, @RequestBody Map<String, List<Long>> permissionData) {

        Role role = roleService.getById(id);
        if (role == null) {
            return EnhancedResult.notFound("角色不存在");
        }

        List<Long> menuIds = permissionData.get("menuIds");

        // 1. 删除该角色原有的权限关联
        roleMenuService.remove(new QueryWrapper<RoleMenu>().eq("role_id", id));

        // 2. 批量插入新的权限关联
        if (menuIds != null && !menuIds.isEmpty()) {
            List<RoleMenu> roleMenus = new ArrayList<>();
            for (Long menuId : menuIds) {
                RoleMenu roleMenu = new RoleMenu();
                roleMenu.setRoleId(id);
                roleMenu.setMenuId(menuId);
                roleMenus.add(roleMenu);
            }
            roleMenuService.saveBatch(roleMenus);
        }

        return EnhancedResult.success("分配权限成功");
    }

    /** 分配角色用户 */
    @PutMapping("/{id}/users")
    public EnhancedResult<String> assignRoleUsers(
            @PathVariable Long id, @RequestBody Map<String, List<Long>> userData) {

        Role role = roleService.getById(id);
        if (role == null) {
            return EnhancedResult.notFound("角色不存在");
        }

        List<Long> userIds = userData.get("userIds");
        if (userIds == null || userIds.isEmpty()) {
            return EnhancedResult.error("请选择要分配的用户");
        }

        // ✅ 修复：实现真实的用户角色分配逻辑
        // 逻辑：将当前角色 ID 追加到对应用户的 roleIds 字段中
        List<User> usersToUpdate = new ArrayList<>();
        String roleIdStr = String.valueOf(id);

        for (Long userId : userIds) {
            User user = userService.getById(userId);
            if (user != null) {
                String currentRoleIds = user.getRoleIds();
                if (currentRoleIds == null || currentRoleIds.isEmpty()) {
                    user.setRoleIds(roleIdStr);
                } else {
                    // 检查是否已存在，避免重复
                    List<String> existingIds = Arrays.asList(currentRoleIds.split(","));
                    if (!existingIds.contains(roleIdStr)) {
                        user.setRoleIds(currentRoleIds + "," + roleIdStr);
                    }
                }
                usersToUpdate.add(user);
            }
        }

        if (!usersToUpdate.isEmpty()) {
            userService.updateBatchById(usersToUpdate);
        }

        return EnhancedResult.success("分配用户成功");
    }
}
