package com.ai.cloud.rbac.dao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import com.ai.cloud.common.core.entity.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 系统配置实体类 对应数据库表 sys_system_config
 *
 * @author libin
 * @version V1.0
 * @since 2026-05-14
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_system_config")
public class SysSystemConfig extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 主键 ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 配置键 */
    @TableField("config_key")
    private String configKey;

    /** 配置值 */
    @TableField("config_value")
    private String configValue;

    /** 配置分组 (basic/email/sms) */
    @TableField("config_group")
    private String configGroup;

    /** 配置说明 */
    @TableField("description")
    private String description;

    /** 排序 */
    @TableField("sort")
    private Integer sort;
}
