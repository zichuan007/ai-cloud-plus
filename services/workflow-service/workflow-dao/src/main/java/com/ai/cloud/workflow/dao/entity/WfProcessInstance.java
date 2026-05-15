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
 * 流程实例业务视图实体类 对应数据库表 wf_process_instance，用于业务侧高频查询
 *
 * @author libin
 * @version V2.0.0
 * @since 2026-05-03
 */
@Data
@TableName("wf_process_instance")
public class WfProcessInstance implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键 ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** Flowable 流程实例 ID */
    @TableField("process_instance_id")
    private String processInstanceId;

    /** 流程定义 Key */
    @TableField("process_def_key")
    private String processDefKey;

    /** 业务主键 (关联业务表) */
    @TableField("business_key")
    private String businessKey;

    /** 业务数据摘要 (用于列表展示) */
    @TableField("business_data_summary")
    private String businessDataSummary;

    /**
     * 状态: RUNNING/COMPLETED/TERMINATED
     *
     * @see com.ai.cloud.workflow.common.enums.ProcessStatusEnum
     */
    @TableField("status")
    private String status;

    /** 当前停留节点 Key */
    @TableField("current_node_key")
    private String currentNodeKey;

    /** 当前处理人 ID (逗号分隔) */
    @TableField("current_assignee")
    private String currentAssignee;

    /** 发起人 ID */
    @TableField("initiator_id")
    private String initiatorId;

    /** 发起人姓名 */
    @TableField("initiator_name")
    private String initiatorName;

    /** 开始时间 */
    @TableField("start_time")
    private LocalDateTime startTime;

    /** 结束时间 */
    @TableField("end_time")
    private LocalDateTime endTime;

    /** 流程总耗时 (秒) */
    @TableField("duration_seconds")
    private Integer durationSeconds;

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
