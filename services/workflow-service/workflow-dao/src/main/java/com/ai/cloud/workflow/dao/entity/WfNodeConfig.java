package com.ai.cloud.workflow.dao.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;

import lombok.Data;

/**
 * 节点策略配置表实体类 对应数据库表 wf_node_config，管理 BPMN 节点的审批人、模式、超时等策略
 *
 * @author libin
 * @version V2.0.0
 * @since 2026-05-03
 */
@Data
@TableName("wf_node_config")
public class WfNodeConfig implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键 ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 流程定义 Key */
    @TableField("process_def_key")
    private String processDefKey;

    /** BPMN 节点定义 Key (UserTask ID) */
    @TableField("node_def_key")
    private String nodeDefKey;

    /** 节点名称 */
    @TableField("node_name")
    private String nodeName;

    /**
     * 分配类型: USER/ROLE/DEPT/POST/API
     *
     * @see com.ai.cloud.workflow.common.enums.AssigneeTypeEnum
     */
    @TableField("assign_type")
    private String assignType;

    /** 分配值 (角色编码/部门ID/表达式) */
    @TableField("assign_value")
    private String assignValue;

    /**
     * 审批模式: ANY(或签)/ALL(会签)/SEQUENTIAL(顺签)
     *
     * @see com.ai.cloud.workflow.common.enums.ApproveModeEnum
     */
    @TableField("approve_mode")
    private String approveMode;

    /** 通过阈值 */
    @TableField("pass_threshold")
    private Integer passThreshold;

    /**
     * 驳回模式: INITIATOR/PREVIOUS/CUSTOM/BPMN
     *
     * @see com.ai.cloud.workflow.common.enums.RejectModeEnum
     */
    @TableField("reject_mode")
    private String rejectMode;

    /** 自定义驳回目标节点 Key */
    @TableField("reject_target_node")
    private String rejectTargetNode;

    /** 超时时长 (小时) */
    @TableField("timeout_hours")
    private BigDecimal timeoutHours;

    /** 超时策略: AUTO_APPROVE/AUTO_TRANSFER */
    @TableField("timeout_strategy")
    private String timeoutStrategy;

    /** 允许转办 (0-否 1-是) */
    @TableField("allow_transfer")
    private Integer allowTransfer;

    /** 允许加签 (0-否 1-是) */
    @TableField("allow_add_sign")
    private Integer allowAddSign;

    /** 找不到人处理策略 */
    @TableField("empty_handler")
    private String emptyHandler;

    /** 是否启用 */
    @TableField("enabled")
    private Integer enabled;

    /** 排序权重 */
    @TableField("sort_order")
    private Integer sortOrder;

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
