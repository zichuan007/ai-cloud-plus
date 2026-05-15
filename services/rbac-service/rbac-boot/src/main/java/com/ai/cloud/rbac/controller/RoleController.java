package com.ai.cloud.rbac.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.validation.Valid;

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

import com.ai.cloud.common.core.response.EnhancedResult;
import com.ai.cloud.common.log.annotation.OperationLog;
import com.ai.cloud.common.web.controller.BaseController;
import com.ai.cloud.rbac.api.dto.AssignPermissionsDto;
import com.ai.cloud.rbac.api.dto.AssignUsersDto;
import com.ai.cloud.rbac.api.dto.RoleDataScopeDTO;
import com.ai.cloud.rbac.dao.entity.Role;
import com.ai.cloud.rbac.service.IRoleService;

import lombok.RequiredArgsConstructor;

/**
 * 角色控制器 提供角色CRUD及权限分配等API接口
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@RestController
@RequestMapping("/rbac/roles")
@RequiredArgsConstructor
public class RoleController extends BaseController {

    private final IRoleService roleService;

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
    @OperationLog(
            module = "角色管理",
            type = OperationLog.OperationType.UPDATE,
            description = "修改角色数据权限")
    public EnhancedResult<String> updateDataScope(@RequestBody RoleDataScopeDTO dto) {
        roleService.updateRoleDataScope(dto);
        return EnhancedResult.success("数据权限修改成功");
    }

    /**
     * 批量新增角色 支持单个新增：前端传入 [role] 即可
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
    @OperationLog(
            module = "角色管理",
            type = OperationLog.OperationType.UPDATE,
            description = "修改角色",
            recordParams = true)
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
    @OperationLog(module = "角色管理", type = OperationLog.OperationType.DELETE, description = "删除角色")
    public EnhancedResult<String> deleteRole(@PathVariable Long id) {
        boolean result = roleService.deleteRoleWithCascade(id);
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
    @OperationLog(module = "角色管理", type = OperationLog.OperationType.DELETE, description = "批量删除角色")
    public EnhancedResult<String> batchDeleteRoles(@RequestBody List<Long> ids) {
        boolean result = roleService.batchDeleteRolesWithCascade(ids);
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
            @PathVariable Long id, @Valid @RequestBody AssignPermissionsDto dto) {

        Role role = roleService.getById(id);
        if (role == null) {
            return EnhancedResult.notFound("角色不存在");
        }

        roleService.assignPermissions(id, dto.getMenuIds());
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
            @PathVariable Long id, @Valid @RequestBody AssignUsersDto dto) {

        Role role = roleService.getById(id);
        if (role == null) {
            return EnhancedResult.notFound("角色不存在");
        }

        List<Long> userIds = dto.getUserIds();
        if (userIds == null || userIds.isEmpty()) {
            return EnhancedResult.error("请选择要分配的用户");
        }

        roleService.assignUsers(id, userIds);
        return EnhancedResult.success("分配用户成功");
    }
}
