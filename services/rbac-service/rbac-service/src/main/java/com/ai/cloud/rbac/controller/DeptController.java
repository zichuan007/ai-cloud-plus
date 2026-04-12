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
import com.ai.cloud.common.core.response.EnhancedResult;
import com.ai.cloud.rbac.dao.entity.Dept;
import com.ai.cloud.rbac.service.IDeptService;

import lombok.RequiredArgsConstructor;

/**
 * 部门控制器 提供部门CRUD及树形结构等API接口
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@RestController
@RequestMapping("/depts")
@RequiredArgsConstructor
public class DeptController extends BaseController {

    private final IDeptService deptService;

    /** 分页查询部门列表 */
    @GetMapping("/page")
    public EnhancedResult<List<Dept>> getDeptList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String deptName,
            @RequestParam(required = false) Integer status) {
        Page<Dept> pageObj = new Page<>(page, pageSize);

        QueryWrapper<Dept> wrapper = new QueryWrapper<>();
        if (deptName != null && !deptName.isEmpty()) {
            wrapper.like("name", deptName);
        }
        if (status != null) {
            wrapper.eq("status", status);
        }

        IPage<Dept> result = deptService.page(pageObj, wrapper);

        return EnhancedResult.successPage(
                result.getRecords(),
                result.getTotal(),
                (int) result.getSize(),
                (int) result.getCurrent());
    }

    /** 查询部门详情 */
    @GetMapping("/{id}")
    public EnhancedResult<Dept> getDeptById(@PathVariable Long id) {
        Dept dept = deptService.getById(id);
        if (dept == null) {
            return EnhancedResult.notFound("部门不存在");
        }
        return EnhancedResult.success(dept);
    }

    /** 新增部门 */
    @PostMapping
    public EnhancedResult<String> addDept(@RequestBody Dept dept) {
        boolean result = deptService.save(dept);
        return result ? EnhancedResult.success("新增部门成功") : EnhancedResult.error("新增部门失败");
    }

    /** 修改部门 */
    @PutMapping("/{id}")
    public EnhancedResult<String> updateDept(@PathVariable Long id, @RequestBody Dept dept) {
        dept.setId(id);
        boolean result = deptService.updateById(dept);
        return result ? EnhancedResult.success("修改部门成功") : EnhancedResult.error("修改部门失败");
    }

    /** 删除部门 */
    @DeleteMapping("/{id}")
    public EnhancedResult<String> deleteDept(@PathVariable Long id) {
        boolean result = deptService.removeById(id);
        return result ? EnhancedResult.success("删除部门成功") : EnhancedResult.error("删除部门失败");
    }

    /** 获取当前用户部门树 (逻辑已下沉至 Service 层) */
    @GetMapping("/tree")
    public EnhancedResult<List<Dept>> getDeptTree() {
        return EnhancedResult.success(deptService.getDeptTreeByCurrentUser());
    }

    /** 批量删除部门 */
    @PostMapping("/batch-delete")
    public EnhancedResult<String> batchDeleteDepts(@RequestBody List<Long> ids) {
        boolean result = deptService.removeBatchByIds(ids);
        return result ? EnhancedResult.success("批量删除部门成功") : EnhancedResult.error("批量删除部门失败");
    }
}
