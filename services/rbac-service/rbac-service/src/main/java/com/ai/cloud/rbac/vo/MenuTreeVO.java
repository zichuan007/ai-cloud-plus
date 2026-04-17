package com.ai.cloud.rbac.vo;

import java.util.List;

import lombok.Data;

/**
 * 菜单树形视图对象 - 仅包含前端渲染必需字段 用于 /menus/user-menus 和 /menus/tree 接口返回
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-17 00:00
 */
@Data
public class MenuTreeVO {

    /** 菜单ID */
    private Long id;

    /** 菜单名称 */
    private String name;

    /** 菜单类型: 1=目录, 2=菜单, 3=按钮 */
    private Integer type;

    /** 路由路径 */
    private String path;

    /** 组件路径 */
    private String component;

    /** 权限标识 */
    private String permission;

    /** 图标 */
    private String icon;

    /** 排序号 */
    private Integer sort;

    /** 是否可见: 0=隐藏, 1=显示 */
    private Integer visible;

    /** 子菜单 */
    private List<MenuTreeVO> children;
}
