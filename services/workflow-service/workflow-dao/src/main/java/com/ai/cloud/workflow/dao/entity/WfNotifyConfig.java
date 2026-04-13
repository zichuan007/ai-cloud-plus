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

    /** 流程定义 Key (为空表示全局) */
    @TableField("process_key")
    private String processKey;

    /** 节点 ID (为空表示全局) */
    @TableField("node_id")
    private String nodeId;

    /** 事件类型 (TASK_CREATED/TASK_COMPLETED/PROCESS_COMPLETED) */
    @TableField("event_type")
    private String eventType;

    /** 启用的渠道编码 (逗号分隔) */
    @TableField("channel_codes")
    private String channelCodes;

    /** 消息模板编码 */
    @TableField("template_code")
    private String templateCode;

    /** 规则启用状态 (0:禁用 1:启用) */
    @TableField("enabled")
    private Integer enabled;
}
