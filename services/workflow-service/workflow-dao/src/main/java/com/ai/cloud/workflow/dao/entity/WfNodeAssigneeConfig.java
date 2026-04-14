package com.ai.cloud.workflow.dao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import com.ai.cloud.common.core.entity.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 节点审批人配置实体类 对应数据库表 wf_node_assignee_config
 *
 * @author libin
 * @version V2.0.0
 * @since 2026-04-14
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("wf_node_assignee_config")
public class WfNodeAssigneeConfig extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("process_def_key")
    private String processDefKey;

    @TableField("node_id")
    private String nodeId;

    @TableField("node_name")
    private String nodeName;

    /** 审批人类型: GROUP/USER/ROLE/DEPT_LEADER/FORM_FIELD/STARTER自选 */
    @TableField("assignee_type")
    private String assigneeType;

    /** 策略配置JSON */
    @TableField("assignee_config")
    private String assigneeConfig;

    /** 审批方式: OR_SIGN(或签)/COUNTER_SIGN(会签)/SEQUENTIAL(依次) */
    @TableField("sign_type")
    private String signType;

    /** 找不到人: TO_ADMIN/TO_INITIATOR/SKIP/REJECT */
    @TableField("empty_handler")
    private String emptyHandler;

    /** 允许转交: 0-否 1-是 */
    @TableField("allow_transfer")
    private Integer allowTransfer;

    /** 允许加签: 0-否 1-是 */
    @TableField("allow_add_sign")
    private Integer allowAddSign;

    /** 超时时间(小时) */
    @TableField("timeout_hours")
    private Integer timeoutHours;

    /** 超时处理: NOTIFY/TRANSFER/ESCALATE */
    @TableField("timeout_handler")
    private String timeoutHandler;

    /** 租户ID */
    @TableField("tenant_id")
    private Long tenantId;
}
