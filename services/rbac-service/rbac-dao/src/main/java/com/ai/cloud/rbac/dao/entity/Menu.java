package com.ai.cloud.rbac.dao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import com.ai.cloud.common.core.entity.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 菜单实体类 对应数据库表 sys_menu
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_menu")
public class Menu extends BaseEntity {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 菜单名称 */
    private String name;

    /** 父级ID */
    private Long parentId;

    /** 菜单类型：1-目录，2-菜单，3-按钮 */
    private Integer type;

    /** 路由地址 */
    private String path;

    /** 组件路径 */
    private String component;

    /** 权限标识 */
    private String permission;

    /** 图标 */
    private String icon;

    /** 排序 */
    private Integer sort;

    /** 是否显示：0-隐藏，1-显示 */
    private Integer visible;

    /** 是否缓存：0-否，1-是 */
    private Integer keepAlive;

    /** 状态：0-禁用，1-启用 */
    private Integer status;

    /** 是否外链：0-否，1-是 */
    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private Integer isExternalLink;

    /** 子菜单列表 */
    @TableField(exist = false)
    private java.util.List<Menu> children;
}
