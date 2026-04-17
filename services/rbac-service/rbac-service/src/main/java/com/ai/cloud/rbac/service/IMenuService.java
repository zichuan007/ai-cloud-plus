package com.ai.cloud.rbac.service;

import java.util.List;

import com.baomidou.mybatisplus.extension.service.IService;

import com.ai.cloud.rbac.dao.entity.Menu;

/**
 * 菜单服务接口
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-17 00:00
 */
public interface IMenuService extends IService<Menu> {

    /**
     * 根据角色ID查询菜单列表
     *
     * @param roleId 角色ID
     * @return 菜单列表
     * @author libin
     * @date 2026-04-17 00:00
     */
    List<Menu> findMenusByRoleId(Long roleId);

    /**
     * 根据用户ID查询菜单列表
     *
     * @param userId 用户ID
     * @return 菜单列表
     * @author libin
     * @date 2026-04-17 00:00
     */
    List<Menu> findMenusByUserId(Long userId);

    /**
     * 构建前端路由树
     *
     * @param menus 菜单列表
     * @return 路由树
     * @author libin
     * @date 2026-04-17 00:00
     */
    List<Menu> buildRouterTree(List<Menu> menus);

    /**
     * 获取用户菜单树 根据用户ID获取其权限范围内的菜单，并构建树形结构
     *
     * @param userId 用户ID
     * @return 菜单树
     * @author libin
     * @date 2026-04-17 00:00
     */
    List<Menu> getUserMenuTree(Long userId);
}
