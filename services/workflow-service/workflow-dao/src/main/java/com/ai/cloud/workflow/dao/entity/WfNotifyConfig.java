package com.ai.cloud.workflow.dao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import com.ai.cloud.common.core.entity.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 通知规则配置实体类 对应数据库表 wf_notify_config
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-11
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("wf_notify_config")
public class WfNotifyConfig extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 规则名称 */
    @TableField("rule_name")
    private String ruleName;

    /** 触发事件类型 (如：APPROVE, REJECT, TIMEOUT) */
    @TableField("event_type")
    private String eventType;

    /** 通知渠道 (如：feishu, dingtalk, wechat_work) */
    @TableField("channel")
    private String channel;

    /** 接收人配置 (JSON) */
    @TableField("receivers")
    private String receivers;

    /** 消息模板内容 */
    @TableField("template_content")
    private String templateContent;

    /** 是否启用：0-禁用 1-启用 */
    @TableField("status")
    private Integer status;

    /** 租户ID */
    @TableField("tenant_id")
    private Long tenantId;
}
