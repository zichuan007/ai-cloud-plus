package com.ai.cloud.rbac.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.ai.cloud.common.core.util.TreeUtil;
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
        // ✅ 使用通用工具类替代手写递归，消除重复代码
        return TreeUtil.buildTree(
                menus,
                Menu::getId,
                Menu::getParentId,
                parentId -> parentId == null || parentId == 0L, // 判断是否为根节点 (parentId=0 或 null)
                Menu::setChildren // 设置子节点
                );
    }

    @Override
    public List<Menu> getUserMenuTree(Long userId) {
        List<Menu> menus = findMenusByUserId(userId);
        return buildRouterTree(menus);
    }
}
