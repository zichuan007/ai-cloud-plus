package com.ai.cloud.rbac.converter;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.ai.cloud.rbac.dao.entity.Menu;
import com.ai.cloud.rbac.vo.MenuTreeVO;

/**
 * 菜单模块转换器 负责 Menu Entity 与 MenuTreeVO 之间的转换，支持递归处理树形结构。
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-18
 */
@Component
public class MenuConverter {

    /**
     * 将菜单实体列表转换为树形 VO 列表
     *
     * @param menus 菜单实体对象列表
     * @return List<MenuTreeVO> 菜单树形视图对象列表
     */
    public List<MenuTreeVO> toDTOList(List<Menu> menus) {
        if (menus == null) {
            return null;
        }
        return menus.stream().map(this::toDTO).collect(Collectors.toList());
    }

    /**
     * 单个菜单实体转 VO (递归处理子菜单)
     *
     * @param menu 菜单实体对象
     * @return MenuTreeVO 菜单树形视图对象
     */
    public MenuTreeVO toDTO(Menu menu) {
        if (menu == null) {
            return null;
        }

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

        // 递归转换子菜单
        if (menu.getChildren() != null && !menu.getChildren().isEmpty()) {
            vo.setChildren(toDTOList(menu.getChildren()));
        }

        return vo;
    }
}
