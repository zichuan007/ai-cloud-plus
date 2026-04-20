package com.ai.cloud.rbac.controller;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;

import org.springframework.security.access.prepost.PreAuthorize;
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
import com.ai.cloud.common.core.entity.UserInfo;
import com.ai.cloud.common.core.exception.BusinessException;
import com.ai.cloud.common.core.response.EnhancedResult;
import com.ai.cloud.common.log.annotation.OperationLog;
import com.ai.cloud.common.security.util.UserContextHolder;
import com.ai.cloud.rbac.api.dto.RoleDataScopeDTO;
import com.ai.cloud.common.core.util.SpringContextUtil;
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

    /**
     * 分页查询角色列表
     *
     * @param page 页码，默认 1
     * @param pageSize 每页条数，默认 10
     * @param roleName 角色名称（模糊查询，可选）
     * @param roleCode 角色编码（精确查询，可选）
     * @param status 角色状态（可选）
     * @return EnhancedResult<List<Role>> 分页角色列表数据
     * @author libin
     * @date 2026-04-17 00:00
     */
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

    /**
     * 查询角色详情
     *
     * @param id 角色唯一标识ID
     * @return EnhancedResult<Map<String, Object>> 角色详情及数据权限部门ID列表
     * @author libin
     * @date 2026-04-17 00:00
     */
    @GetMapping("/{id}")
    public EnhancedResult<Map<String, Object>> getRoleById(@PathVariable Long id) {

        Role role = roleService.getById(id);
        if (role == null) {
            return EnhancedResult.notFound("角色不存在");
        }

        // 组装返回数据，包含 deptIds
        Map<String, Object> result = new HashMap<>();
        result.put("role", role);

        // 如果是自定义数据权限，查询关联的部门 ID
        if (role.getDataScope() != null && role.getDataScope() == 5) {
            result.put("deptIds", roleService.getRoleDeptIds(id));
        } else {
            result.put("deptIds", new ArrayList<>());
        }

        return EnhancedResult.success(result);
    }

    /**
     * 修改角色数据权限范围 (仅管理员)
     *
     * @param dto 数据权限范围更新对象
     * @return EnhancedResult<String> 操作结果信息
     * @author libin
     * @date 2026-04-17 00:00
     */
    @PutMapping("/dataScope")
    @PreAuthorize("hasRole('ADMIN')")
    @OperationLog(module = "角色管理", type = OperationLog.OperationType.UPDATE, description = "修改角色数据权限")
    public EnhancedResult<String> updateDataScope(@RequestBody RoleDataScopeDTO dto) {
        roleService.updateRoleDataScope(dto);
        return EnhancedResult.success("数据权限修改成功");
    }

    /**
     * 批量新增角色
     * 支持单个新增：前端传入 [role] 即可
     *
     * @param roles 角色实体对象列表
     * @return EnhancedResult<String> 操作结果信息
     * @author libin
     * @date 2026-04-17 00:00
     */
    @PostMapping("/batch")
    @OperationLog(
            module = "角色管理",
            type = OperationLog.OperationType.CREATE,
            description = "新增角色(支持批量)",
            recordParams = true)
    public EnhancedResult<String> addRoles(@RequestBody List<Role> roles) {

        boolean result = roleService.saveBatch(roles);
        if (result) {
            return EnhancedResult.success("新增角色成功");
        } else {
            return EnhancedResult.error("新增角色失败");
        }
    }

    /**
     * 修改角色
     *
     * @param id 角色唯一标识ID
     * @param role 角色更新数据对象
     * @return EnhancedResult<String> 操作结果信息
     * @author libin
     * @date 2026-04-17 00:00
     */
    @PutMapping("/{id}")
    @OperationLog(module = "角色管理", type = OperationLog.OperationType.UPDATE, description = "修改角色", recordParams = true)
    public EnhancedResult<String> updateRole(@PathVariable Long id, @RequestBody Role role) {

        role.setId(id);
        boolean result = roleService.updateById(role);
        if (result) {
            return EnhancedResult.success("修改角色成功");
        } else {
            return EnhancedResult.error("修改角色失败");
        }
    }

    /**
     * 删除角色 (级联清理关联表)
     *
     * @param id 角色唯一标识ID
     * @return EnhancedResult<String> 操作结果信息
     * @author libin
     * @date 2026-04-17 00:00
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @OperationLog(module = "角色管理", type = OperationLog.OperationType.DELETE, description = "删除角色")
    public EnhancedResult<String> deleteRole(@PathVariable Long id) {

        // 1. 清理角色-菜单关联
        roleMenuService.remove(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<com.ai.cloud.rbac.dao.entity.RoleMenu>().eq("role_id", id));

        // 2. 清理角色-用户关联
        com.ai.cloud.rbac.dao.mapper.UserRoleMapper userRoleMapper =
                SpringContextUtil.getBean(com.ai.cloud.rbac.dao.mapper.UserRoleMapper.class);
        userRoleMapper.deleteByRoleId(id);

        // 3. 清理角色-部门关联 (自定义权限)
        roleDeptMapper.deleteByRoleId(id);

        // 4. 删除角色
        boolean result = roleService.removeById(id);
        if (result) {
            return EnhancedResult.success("删除角色成功");
        } else {
            return EnhancedResult.error("删除角色失败");
        }
    }

    /**
     * 批量删除角色 (级联清理关联表)
     *
     * @param ids 角色ID列表
     * @return EnhancedResult<String> 操作结果信息
     * @author libin
     * @date 2026-04-17 00:00
     */
    @PostMapping("/batch-delete")
    @PreAuthorize("hasRole('ADMIN')")
    @OperationLog(module = "角色管理", type = OperationLog.OperationType.DELETE, description = "批量删除角色")
    public EnhancedResult<String> batchDeleteRoles(@RequestBody List<Long> ids) {
        // ✅ 权限校验：批量删除需要管理员权限
        checkAdminPermission();

        // 1. 清理所有关联数据
        for (Long roleId : ids) {
            roleMenuService.remove(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<com.ai.cloud.rbac.dao.entity.RoleMenu>().eq("role_id", roleId));
            com.ai.cloud.rbac.dao.mapper.UserRoleMapper userRoleMapper =
                    SpringContextUtil.getBean(com.ai.cloud.rbac.dao.mapper.UserRoleMapper.class);
            userRoleMapper.deleteByRoleId(roleId);
            roleDeptMapper.deleteByRoleId(roleId);
        }

        // 2. 批量删除角色
        boolean result = roleService.removeBatchByIds(ids);
        if (result) {
            return EnhancedResult.success("批量删除角色成功");
        } else {
            return EnhancedResult.error("批量删除角色失败");
        }
    }

    /**
     * 分配角色权限
     *
     * @param id 角色唯一标识ID
     * @param dto 包含菜单ID列表的DTO对象
     * @return EnhancedResult<String> 操作结果信息
     * @author libin
     * @date 2026-04-17 00:00
     */
    @PutMapping("/{id}/permissions")
    @OperationLog(module = "角色管理", type = OperationLog.OperationType.UPDATE, description = "分配角色权限")
    public EnhancedResult<String> assignRolePermissions(
            @PathVariable Long id, @Valid @RequestBody AssignPermissionsDTO dto) {

        Role role = roleService.getById(id);
        if (role == null) {
            return EnhancedResult.notFound("角色不存在");
        }

        List<Long> menuIds = dto.getMenuIds();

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

    /**
     * 分配角色用户
     *
     * @param id 角色唯一标识ID
     * @param dto 包含用户ID列表的DTO对象
     * @return EnhancedResult<String> 操作结果信息
     * @author libin
     * @date 2026-04-17 00:00
     */
    @PutMapping("/{id}/users")
    @OperationLog(module = "角色管理", type = OperationLog.OperationType.UPDATE, description = "分配角色用户")
    public EnhancedResult<String> assignRoleUsers(
            @PathVariable Long id, @Valid @RequestBody AssignUsersDTO dto) {

        Role role = roleService.getById(id);
        if (role == null) {
            return EnhancedResult.notFound("角色不存在");
        }

        List<Long> userIds = dto.getUserIds();
        if (userIds == null || userIds.isEmpty()) {
            return EnhancedResult.error("请选择要分配的用户");
        }

        // ✅ 修复：实现真实的用户角色分配逻辑
        // 逻辑：将当前角色 ID 追加到对应用户的 roleIds 字段中
        List<User> usersToUpdate = new ArrayList<>();
        String roleIdStr = String.valueOf(id);

        // ✅ 修复 N+1 查询：使用批量查询替代循环单条查询
        List<User> users = userService.listByIds(userIds);
        for (User user : users) {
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

        if (!usersToUpdate.isEmpty()) {
            userService.updateBatchById(usersToUpdate);
        }

        return EnhancedResult.success("分配用户成功");
    }

    /** 管理员权限校验 只有管理员才能执行批量删除等敏感操作 */
    private void checkAdminPermission() {
        UserInfo userInfo = UserContextHolder.getUserInfo();
        if (userInfo == null) {
            throw new BusinessException("用户未登录");
        }

        if (!Boolean.TRUE.equals(userInfo.getIsAdmin())) {
            throw new BusinessException("只有管理员才能执行此操作");
        }
    }

    /** 分配权限请求 DTO */
    @lombok.Data
    public static class AssignPermissionsDTO {
        private List<Long> menuIds;
    }

    /** 分配用户请求 DTO */
    @lombok.Data
    public static class AssignUsersDTO {
        @NotEmpty(message = "用户ID列表不能为空")
        private List<Long> userIds;
    }
}
