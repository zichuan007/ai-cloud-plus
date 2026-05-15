package com.ai.cloud.workflow.dao.entity;

import java.io.Serializable;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;

import lombok.Data;

/**
 * 审批操作流水表实体类 对应数据库表 wf_approval_record，全量记录审批操作供审计追溯
 *
 * @author libin
 * @version V2.0.0
 * @since 2026-05-03
 */
@Data
@TableName("wf_approval_record")
public class WfApprovalRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键 ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 流程实例 ID */
    @TableField("process_instance_id")
    private String processInstanceId;

    /** 任务 ID */
    @TableField("task_id")
    private String taskId;

    /** 节点定义 Key */
    @TableField("node_def_key")
    private String nodeDefKey;

    /** 节点名称 */
    @TableField("node_name")
    private String nodeName;

    /** 操作人 ID */
    @TableField("operator_id")
    private String operatorId;

    /** 操作人姓名 */
    @TableField("operator_name")
    private String operatorName;

    /**
     * 动作: APPROVE/REJECT/TRANSFER/DELEGATE/ADD_SIGN/RECALL
     *
     * @see com.ai.cloud.workflow.common.enums.ApprovalActionEnum
     */
    @TableField("action")
    private String action;

    /** 审批意见 */
    @TableField("comment")
    private String comment;

    /** 附件列表 (URL 数组 JSON) */
    @TableField("attachments")
    private String attachments;

    /**
     * 流转分类: NORMAL/REJECT/RETURN/TRANSFER
     *
     * @see com.ai.cloud.workflow.common.enums.ApprovalActionEnum
     */
    @TableField("flow_type")
    private String flowType;

    /** 来源节点 Key */
    @TableField("source_node_key")
    private String sourceNodeKey;

    /** 目标节点 Key */
    @TableField("target_node_key")
    private String targetNodeKey;

    /** 转办/委派/加签目标人 ID */
    @TableField("target_user_id")
    private String targetUserId;

    /** 目标人姓名 */
    @TableField("target_user_name")
    private String targetUserName;

    /** 操作时间 */
    @TableField("action_time")
    private LocalDateTime actionTime;

    /** 租户 ID */
    @TableField("tenant_id")
    private String tenantId;

    /** 创建人 ID */
    @TableField("create_user_id")
    private String createUserId;

    /** 创建人工号 */
    @TableField("create_user_no")
    private String createUserNo;

    /** 创建人姓名 */
    @TableField("create_user_name")
    private String createUserName;

    /** 创建时间 */
    @TableField("create_time")
    private LocalDateTime createTime;

    /** 更新人 ID */
    @TableField("update_user_id")
    private String updateUserId;

    /** 更新人工号 */
    @TableField("update_user_no")
    private String updateUserNo;

    /** 更新人姓名 */
    @TableField("update_user_name")
    private String updateUserName;

    /** 更新时间 */
    @TableField("update_time")
    private LocalDateTime updateTime;

    /** 逻辑删除 (0/1) */
    @TableField("delete_flag")
    private Integer deleteFlag;

    /** 数据状态 (0/1) */
    @TableField("valid_status")
    private Integer validStatus;

    /** 链路追踪 ID */
    @TableField("trace_id")
    private String traceId;

    /** 备注 */
    @TableField("remark")
    private String remark;

    /** 乐观锁版本号 */
    @Version
    @TableField("data_version")
    private Integer dataVersion;
}
