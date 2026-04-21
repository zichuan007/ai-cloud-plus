package com.ai.cloud.rbac.dao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import com.ai.cloud.common.core.entity.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 通知渠道配置实体类 (RBAC 系统库版本) 对应数据库表 sys_notify_channel
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-20
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_notify_channel")
public class SysNotifyChannel extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 主键 ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 渠道编码 (feishu/dingtalk/wechat_work) */
    @TableField("channel_code")
    private String channelCode;

    /** 渠道名称 */
    @TableField("channel_name")
    private String channelName;

    /** 是否启用 (0:禁用 1:启用) */
    @TableField("enabled")
    private Integer enabled;

    /** 渠道配置 JSON (存储 App ID, Secret 等) */
    @TableField("config_json")
    private String configJson;

    /** 排序 */
    @TableField("sort")
    private Integer sort;
}
