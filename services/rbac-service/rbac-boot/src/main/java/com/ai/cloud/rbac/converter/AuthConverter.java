package com.ai.cloud.rbac.converter;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.ai.cloud.rbac.dao.entity.Menu;
import com.ai.cloud.rbac.vo.MenuTreeVO;

/**
 * 认证模块转换器 负责 Entity 与 VO/DTO 之间的转换，保持 Controller 和 Service 的整洁。
 *
 * @deprecated 菜单转换逻辑已迁移至 {@link MenuConverter}，此类保留用于后续扩展其他认证相关转换。
 * @author libin
 * @version V1.0
 * @since 2026-04-17
 */
@Deprecated
@Component
public class AuthConverter {

    /** 将菜单实体列表转换为树形 VO 列表 */
    public List<MenuTreeVO> toMenuTreeVOList(List<Menu> menus) {
        if (menus == null) {
            return null;
        }
        return menus.stream().map(this::toMenuTreeVO).collect(Collectors.toList());
    }

    /** 单个菜单实体转 VO (递归处理子菜单) */
    public MenuTreeVO toMenuTreeVO(Menu menu) {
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
            vo.setChildren(toMenuTreeVOList(menu.getChildren()));
        }

        return vo;
    }
}
