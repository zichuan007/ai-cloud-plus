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
import com.ai.cloud.rbac.dao.entity.Menu;
import com.ai.cloud.rbac.service.IMenuService;
import com.ai.cloud.rbac.utils.UserContextHolder;

import lombok.RequiredArgsConstructor;

/**
 * 菜单控制器 提供菜单CRUD及树形结构等API接口
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@RestController
@RequestMapping("/menus")
@RequiredArgsConstructor
public class MenuController extends BaseController {

    private final IMenuService menuService;

    /** 分页查询菜单列表 */
    @GetMapping("/page")
    public MultiResponse<Menu> getMenuList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String menuName,
            @RequestParam(required = false) Integer status) {
        // 创建分页对象
        Page<Menu> pageObj = new Page<>(page, pageSize);

        // 构建查询条件
        QueryWrapper<Menu> wrapper = new QueryWrapper<>();
        if (menuName != null && !menuName.isEmpty()) {
            wrapper.like("menu_name", menuName);
        }
        if (status != null) {
            wrapper.eq("status", status);
        }

        IPage<Menu> result = menuService.page(pageObj, wrapper);

        // 直接从IPage获取数据并创建MultiResponse，不使用任何工具类转换
        return MultiResponse.success(
                result.getRecords(),
                result.getTotal(),
                (int) result.getSize(),
                (int) result.getCurrent());
    }

    /** 查询菜单列表（非分页） */
    @GetMapping
    public SingleResponse<List<Menu>> getAllMenuList() {

        List<Menu> menus = menuService.list();
        return SingleResponse.success(menus);
    }

    /** 查询菜单详情 */
    @GetMapping("/{id}")
    public SingleResponse<Menu> getMenuById(@PathVariable Long id) {

        Menu menu = menuService.getById(id);
        if (menu == null) {
            // 这里仍然返回空数据，错误处理由全局异常处理器处理
            return SingleResponse.empty();
        }
        return SingleResponse.success(menu);
    }

    /** 新增菜单 */
    @PostMapping
    public SingleResponse<String> addMenu(@RequestBody Menu menu) {

        boolean result = menuService.save(menu);
        if (result) {
            return SingleResponse.success("新增菜单成功");
        } else {
            return SingleResponse.success("新增菜单失败");
        }
    }

    /** 修改菜单 */
    @PutMapping("/{id}")
    public SingleResponse<String> updateMenu(@PathVariable Long id, @RequestBody Menu menu) {

        menu.setId(id);
        boolean result = menuService.updateById(menu);
        if (result) {
            return SingleResponse.success("修改菜单成功");
        } else {
            return SingleResponse.success("修改菜单失败");
        }
    }

    /** 删除菜单 */
    @DeleteMapping("/{id}")
    public SingleResponse<String> deleteMenu(@PathVariable Long id) {

        boolean result = menuService.removeById(id);
        if (result) {
            return SingleResponse.success("删除菜单成功");
        } else {
            return SingleResponse.success("删除菜单失败");
        }
    }

    /** 获取用户菜单树 */
    @GetMapping("/tree/{userId}")
    public SingleResponse<Object> getUserMenuTree(@PathVariable String userId) {

        Long userIdNum;
        try {
            userIdNum = Long.parseLong(userId);
        } catch (NumberFormatException e) {
            // 这里假设有一个全局异常处理器来处理错误
            return SingleResponse.empty();
        }

        List<Menu> menus = menuService.findMenusByUserId(userIdNum);
        Object tree = menuService.buildRouterTree(menus);
        return SingleResponse.success(tree);
    }

    /** 获取当前用户菜单树（与前端API路径对应） */
    @GetMapping("/user-menus")
    public SingleResponse<Object> getCurrentUserMenus() {
        // 从当前用户上下文获取用户ID
        Long userId = UserContextHolder.getUserId();
        if (userId == null) {
            // 这里假设有一个全局异常处理器来处理错误
            return SingleResponse.empty();
        }

        List<Menu> menus = menuService.findMenusByUserId(userId);
        Object tree = menuService.buildRouterTree(menus);
        return SingleResponse.success(tree);
    }
}
