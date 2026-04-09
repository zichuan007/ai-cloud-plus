package com.ai.cloud.rbac.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.ai.cloud.rbac.dao.entity.Menu;
import com.ai.cloud.rbac.dao.mapper.MenuMapper;
import com.ai.cloud.rbac.service.IMenuService;

import lombok.RequiredArgsConstructor;

/**
 * 菜单服务实现类 提供菜单CRUD及角色菜单关联等业务逻辑
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Service
@RequiredArgsConstructor
public class MenuServiceImpl extends ServiceImpl<MenuMapper, Menu> implements IMenuService {

    private final MenuMapper menuMapper;

    @Override
    public List<Menu> findMenusByRoleId(Long roleId) {

        return menuMapper.selectMenusByRoleId(roleId);
    }

    @Override
    public List<Menu> findMenusByUserId(Long userId) {

        return menuMapper.selectMenusByUserId(userId);
    }

    @Override
    public List<Menu> buildRouterTree(List<Menu> menus) {
        // 构建前端路由树的逻辑
        // 这里需要递归构建树形结构
        return buildTree(menus, 0L);
    }

    /**
     * 递归构建菜单树
     *
     * @param menus 菜单列表
     * @param parentId 父级ID
     * @return 树形结构
     */
    private List<Menu> buildTree(List<Menu> menus, Long parentId) {

        List<Menu> result = new java.util.ArrayList<>();

        for (Menu menu : menus) {
            Long menuParentId = menu.getParentId() != null ? menu.getParentId() : 0L;
            if (menuParentId.equals(parentId)) {
                Menu menuNode = new Menu();
                // 复制菜单信息
                menuNode.setId(menu.getId());
                menuNode.setName(menu.getName());
                menuNode.setParentId(menu.getParentId());
                menuNode.setType(menu.getType());
                menuNode.setPath(menu.getPath());
                menuNode.setComponent(menu.getComponent());
                menuNode.setPermission(menu.getPermission());
                menuNode.setIcon(menu.getIcon());
                menuNode.setSort(menu.getSort());
                menuNode.setStatus(menu.getStatus());

                // 递归构建子菜单
                List<Menu> children = buildTree(menus, menu.getId());
                if (children != null && !children.isEmpty()) {
                    menuNode.setChildren(children);
                }

                result.add(menuNode);
            }
        }

        return result;
    }

    @Override
    public List<Menu> getUserMenuTree(Long userId) {
        // 获取用户菜单列表
        List<Menu> menus = findMenusByUserId(userId);
        // 构建树形结构
        return buildRouterTree(menus);
    }
}
