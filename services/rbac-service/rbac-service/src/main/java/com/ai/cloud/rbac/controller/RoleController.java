package com.ai.cloud.rbac.controller;

import java.util.List;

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
import com.ai.cloud.common.core.response.MultiResponse;
import com.ai.cloud.common.core.response.SingleResponse;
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
@RequestMapping("/roles")
@RequiredArgsConstructor
public class RoleController extends BaseController {

    private final IRoleService roleService;

    /** 分页查询角色列表 */
    @GetMapping("/page")
    public MultiResponse<Role> getRoleList(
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

        // 直接从IPage获取数据并创建MultiResponse，不使用任何工具类转换
        return MultiResponse.success(
                result.getRecords(),
                result.getTotal(),
                (int) result.getSize(),
                (int) result.getCurrent());
    }

    /** 查询角色详情 */
    @GetMapping("/{id}")
    public SingleResponse<Role> getRoleById(@PathVariable Long id) {

        Role role = roleService.getById(id);
        if (role == null) {
            // 这里仍然返回空数据，错误处理由全局异常处理器处理
            return SingleResponse.empty();
        }
        return SingleResponse.success(role);
    }

    /** 新增角色 */
    @PostMapping
    public SingleResponse<String> addRole(@RequestBody Role role) {

        boolean result = roleService.save(role);
        if (result) {
            return SingleResponse.success("新增角色成功");
        } else {
            return SingleResponse.success("新增角色失败");
        }
    }

    /** 修改角色 */
    @PutMapping("/{id}")
    public SingleResponse<String> updateRole(@PathVariable Long id, @RequestBody Role role) {

        role.setId(id);
        boolean result = roleService.updateById(role);
        if (result) {
            return SingleResponse.success("修改角色成功");
        } else {
            return SingleResponse.success("修改角色失败");
        }
    }

    /** 删除角色 */
    @DeleteMapping("/{id}")
    public SingleResponse<String> deleteRole(@PathVariable Long id) {

        boolean result = roleService.removeById(id);
        if (result) {
            return SingleResponse.success("删除角色成功");
        } else {
            return SingleResponse.success("删除角色失败");
        }
    }

    /** 批量删除角色 */
    @PostMapping("/batch-delete")
    public SingleResponse<String> batchDeleteRoles(@RequestBody List<Long> ids) {

        boolean result = roleService.removeBatchByIds(ids);
        if (result) {
            return SingleResponse.success("批量删除角色成功");
        } else {
            return SingleResponse.success("批量删除角色失败");
        }
    }
}
