package com.ai.cloud.rbac.controller;

import java.util.List;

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

import com.ai.cloud.common.core.controller.BaseController;
import com.ai.cloud.common.core.response.EnhancedResult;
import com.ai.cloud.common.log.annotation.OperationLog;
import com.ai.cloud.common.security.util.UserContextHolder;
import com.ai.cloud.rbac.converter.MenuConverter;
import com.ai.cloud.rbac.dao.entity.Menu;
import com.ai.cloud.rbac.service.IMenuService;
import com.ai.cloud.rbac.vo.MenuTreeVO;

import lombok.RequiredArgsConstructor;

/**
 * 菜单控制器 提供菜单CRUD及树形结构等API接口
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@RestController
@RequestMapping("/rbac/menus")
@RequiredArgsConstructor
public class MenuController extends BaseController {

    private final IMenuService menuService;
    private final MenuConverter menuConverter;

    /**
     * 分页查询菜单列表
     *
     * @param page 页码，默认 1
     * @param pageSize 每页条数，默认 10
     * @param menuName 菜单名称（模糊查询，可选）
     * @param status 菜单状态（可选）
     * @return EnhancedResult<List<Menu>> 分页菜单列表数据
     * @author libin
     * @date 2026-04-17 00:00
     */
    @GetMapping("/page")
    public EnhancedResult<List<Menu>> getMenuList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String menuName,
            @RequestParam(required = false) Integer status) {
        // 创建分页对象
        Page<Menu> pageObj = new Page<>(page, pageSize);

        // 构建查询条件
        QueryWrapper<Menu> wrapper = new QueryWrapper<>();
        if (menuName != null && !menuName.isEmpty()) {
            wrapper.like("name", menuName);
        }
        if (status != null) {
            wrapper.eq("status", status);
        }

        IPage<Menu> result = menuService.page(pageObj, wrapper);

        return EnhancedResult.successPage(
                result.getRecords(),
                result.getTotal(),
                (int) result.getSize(),
                (int) result.getCurrent());
    }

    /**
     * 查询菜单列表（非分页）
     *
     * @return EnhancedResult<List<Menu>> 全量菜单列表数据
     * @author libin
     * @date 2026-04-17 00:00
     */
    @GetMapping
    public EnhancedResult<List<Menu>> getAllMenuList() {

        List<Menu> menus = menuService.list();
        return EnhancedResult.success(menus);
    }

    /**
     * 查询菜单树（用于菜单管理页面展示）
     *
     * @return EnhancedResult<List<MenuTreeVO>> 菜单树形结构数据
     * @author libin
     * @date 2026-04-17 00:00
     */
    @GetMapping("/tree")
    public EnhancedResult<List<MenuTreeVO>> getMenuTree() {
        List<Menu> menus = menuService.list();
        List<Menu> tree = menuService.buildRouterTree(menus);
        return EnhancedResult.success(menuConverter.toDTOList(tree));
    }

    /**
     * 查询菜单详情
     *
     * @param id 菜单唯一标识ID
     * @return EnhancedResult<Menu> 菜单详情数据
     * @author libin
     * @date 2026-04-17 00:00
     */
    @GetMapping("/{id}")
    public EnhancedResult<Menu> getMenuById(@PathVariable Long id) {

        Menu menu = menuService.getById(id);
        if (menu == null) {
            return EnhancedResult.notFound("菜单不存在");
        }
        return EnhancedResult.success(menu);
    }

    /**
     * 新增菜单
     *
     * @param menu 菜单实体对象
     * @return EnhancedResult<String> 操作结果信息
     * @author libin
     * @date 2026-04-17 00:00
     */
    @PostMapping
    @OperationLog(
            module = "菜单管理",
            type = OperationLog.OperationType.CREATE,
            description = "新增菜单",
            recordParams = true)
    public EnhancedResult<String> addMenu(@Valid @RequestBody Menu menu) {

        boolean result = menuService.save(menu);
        if (result) {
            return EnhancedResult.success("新增菜单成功");
        } else {
            return EnhancedResult.error("新增菜单失败");
        }
    }

    /**
     * 批量新增菜单
     *
     * @param menus 菜单实体对象列表
     * @return EnhancedResult<String> 操作结果信息
     * @author libin
     * @date 2026-04-17 00:00
     */
    @PostMapping("/batch")
    @OperationLog(
            module = "菜单管理",
            type = OperationLog.OperationType.CREATE,
            description = "批量新增菜单",
            recordParams = true)
    public EnhancedResult<String> batchAddMenu(@Valid @RequestBody List<Menu> menus) {

        boolean result = menuService.saveBatch(menus);
        if (result) {
            return EnhancedResult.success("批量新增菜单成功");
        } else {
            return EnhancedResult.error("批量新增菜单失败");
        }
    }

    /**
     * 修改菜单
     *
     * @param id 菜单唯一标识ID
     * @param menu 菜单更新数据对象
     * @return EnhancedResult<String> 操作结果信息
     * @author libin
     * @date 2026-04-17 00:00
     */
    @PutMapping("/{id}")
    @OperationLog(
            module = "菜单管理",
            type = OperationLog.OperationType.UPDATE,
            description = "修改菜单",
            recordParams = true)
    public EnhancedResult<String> updateMenu(@PathVariable Long id, @Valid @RequestBody Menu menu) {

        menu.setId(id);
        boolean result = menuService.updateById(menu);
        if (result) {
            return EnhancedResult.success("修改菜单成功");
        } else {
            return EnhancedResult.error("修改菜单失败");
        }
    }

    /**
     * 删除菜单
     *
     * @param id 菜单唯一标识ID
     * @return EnhancedResult<String> 操作结果信息
     * @author libin
     * @date 2026-04-17 00:00
     */
    @DeleteMapping("/{id}")
    @OperationLog(module = "菜单管理", type = OperationLog.OperationType.DELETE, description = "删除菜单")
    public EnhancedResult<String> deleteMenu(@PathVariable Long id) {

        boolean result = menuService.removeById(id);
        if (result) {
            return EnhancedResult.success("删除菜单成功");
        } else {
            return EnhancedResult.error("删除菜单失败");
        }
    }

    /**
     * 批量删除菜单
     *
     * @param ids 菜单ID列表
     * @return EnhancedResult<String> 操作结果信息
     * @author libin
     * @date 2026-04-17 00:00
     */
    @PostMapping("/batch-delete")
    @OperationLog(module = "菜单管理", type = OperationLog.OperationType.DELETE, description = "批量删除菜单")
    public EnhancedResult<String> batchDeleteMenu(@RequestBody List<Long> ids) {

        boolean result = menuService.removeByIds(ids);
        if (result) {
            return EnhancedResult.success("批量删除菜单成功");
        } else {
            return EnhancedResult.error("批量删除菜单失败");
        }
    }

    /**
     * 获取当前用户菜单树（与前端API路径对应）
     *
     * @return EnhancedResult<List<MenuTreeVO>> 当前用户菜单树数据
     * @author libin
     * @date 2026-04-17 00:00
     */
    @GetMapping("/user-menus")
    public EnhancedResult<List<MenuTreeVO>> getCurrentUserMenus() {
        Long userId = UserContextHolder.getCurrentUserId();
        if (userId == null) {
            return EnhancedResult.unauthorized("用户未登录");
        }

        List<Menu> menus = menuService.findMenusByUserId(userId);
        List<Menu> tree = menuService.buildRouterTree(menus);
        return EnhancedResult.success(menuConverter.toDTOList(tree));
    }

    /**
     * 获取用户菜单树
     *
     * @param userId 用户唯一标识ID（字符串格式）
     * @return EnhancedResult<List<MenuTreeVO>> 用户菜单树数据
     * @author libin
     * @date 2026-04-17 00:00
     */
    @GetMapping("/tree/{userId}")
    public EnhancedResult<List<MenuTreeVO>> getUserMenuTree(@PathVariable String userId) {

        Long userIdNum;
        try {
            userIdNum = Long.parseLong(userId);
        } catch (NumberFormatException e) {
            return EnhancedResult.badRequest("用户ID格式不正确");
        }

        List<Menu> menus = menuService.findMenusByUserId(userIdNum);
        List<Menu> tree = menuService.buildRouterTree(menus);
        return EnhancedResult.success(menuConverter.toDTOList(tree));
    }

    /** Sentinel 降级方法 (如需) */
}
