package com.ai.cloud.wechat.oas.dao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import com.ai.cloud.common.core.entity.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 自定义菜单实体类
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-11
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("wechat_oa_menu")
public class WechatMenu extends BaseEntity {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 公众号ID */
    private Long accountId;

    /** 菜单名称 */
    private String name;

    /** 父菜单ID（0表示一级菜单） */
    private Long parentId;

    /** 菜单类型：1-一级菜单，2-二级菜单 */
    private Integer menuType;

    /** 动作类型：view-跳转网页, click-点击推事件, miniprogram-跳转小程序 */
    private String actionType;

    /** 网页链接（view/miniprogram类型） */
    private String url;

    /** 小程序 AppID */
    private String miniProgramAppId;

    /** 小程序页面路径 */
    private String miniProgramPagePath;

    /** 菜单 KEY（click类型） */
    private String menuKey;

    /** 排序 */
    private Integer sort;

    /** 状态：0-草稿，1-已发布 */
    private Integer status;
}
