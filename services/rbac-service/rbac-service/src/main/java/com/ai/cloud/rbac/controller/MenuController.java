package com.ai.cloud.rbac.controller;

import java.util.List;
import java.util.stream.Collectors;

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
import com.ai.cloud.common.security.util.UserContextHolder;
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
@RequestMapping("/menus")
@RequiredArgsConstructor
public class MenuController extends BaseController {

    private final IMenuService menuService;

    /** 分页查询菜单列表 */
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

    /** 查询菜单列表（非分页） */
    @GetMapping
    public EnhancedResult<List<Menu>> getAllMenuList() {

        List<Menu> menus = menuService.list();
        return EnhancedResult.success(menus);
    }

    /** 查询菜单树（用于菜单管理页面展示） */
    @GetMapping("/tree")
    public EnhancedResult<List<MenuTreeVO>> getMenuTree() {
        List<Menu> menus = menuService.list();
        List<Menu> tree = menuService.buildRouterTree(menus);
        return EnhancedResult.success(convertToVO(tree));
    }

    /** 查询菜单详情 */
    @GetMapping("/{id}")
    public EnhancedResult<Menu> getMenuById(@PathVariable Long id) {

        Menu menu = menuService.getById(id);
        if (menu == null) {
            return EnhancedResult.notFound("菜单不存在");
        }
        return EnhancedResult.success(menu);
    }

    /** 新增菜单 */
    @PostMapping
    public EnhancedResult<String> addMenu(@RequestBody Menu menu) {

        boolean result = menuService.save(menu);
        if (result) {
            return EnhancedResult.success("新增菜单成功");
        } else {
            return EnhancedResult.error("新增菜单失败");
        }
    }

    /** 修改菜单 */
    @PutMapping("/{id}")
    public EnhancedResult<String> updateMenu(@PathVariable Long id, @RequestBody Menu menu) {

        menu.setId(id);
        boolean result = menuService.updateById(menu);
        if (result) {
            return EnhancedResult.success("修改菜单成功");
        } else {
            return EnhancedResult.error("修改菜单失败");
        }
    }

    /** 删除菜单 */
    @DeleteMapping("/{id}")
    public EnhancedResult<String> deleteMenu(@PathVariable Long id) {

        boolean result = menuService.removeById(id);
        if (result) {
            return EnhancedResult.success("删除菜单成功");
        } else {
            return EnhancedResult.error("删除菜单失败");
        }
    }

    /** 获取当前用户菜单树（与前端API路径对应） */
    @GetMapping("/user-menus")
    public EnhancedResult<List<MenuTreeVO>> getCurrentUserMenus() {
        Long userId = UserContextHolder.getCurrentUserId();
        if (userId == null) {
            return EnhancedResult.unauthorized("用户未登录");
        }

        List<Menu> menus = menuService.findMenusByUserId(userId);
        List<Menu> tree = menuService.buildRouterTree(menus);
        return EnhancedResult.success(convertToVO(tree));
    }

    /** 获取用户菜单树 */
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
        return EnhancedResult.success(convertToVO(tree));
    }

    /** 将 Menu 实体转换为 MenuTreeVO */
    private List<MenuTreeVO> convertToVO(List<Menu> menus) {
        return menus.stream().map(this::toVO).collect(Collectors.toList());
    }

    /** 单个菜单转换 */
    private MenuTreeVO toVO(Menu menu) {
        MenuTreeVO vo = new MenuTreeVO();
        vo.setId(menu.getId());
        vo.setName(menu.getName());
        vo.setType(menu.getType());
        vo.setPath(menu.getPath());
        vo.setComponent(menu.getComponent());
        vo.setPermission(menu.getPermission());
        vo.setIcon(menu.getIcon());
        vo.setSort(menu.getSort());
        vo.setVisible(menu.getVisible());
        if (menu.getChildren() != null && !menu.getChildren().isEmpty()) {
            vo.setChildren(convertToVO(menu.getChildren()));
        }
        return vo;
    }
}
