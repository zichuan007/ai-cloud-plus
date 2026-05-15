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
 * 任务业务视图实体类 对应数据库表 wf_task，用于业务侧任务查询
 *
 * @author libin
 * @version V2.0.0
 * @since 2026-05-03
 */
@Data
@TableName("wf_task")
public class WfTask implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键 ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** Flowable 任务 ID */
    @TableField("task_id")
    private String taskId;

    /** 流程实例 ID */
    @TableField("process_instance_id")
    private String processInstanceId;

    /** 流程定义 Key */
    @TableField("process_def_key")
    private String processDefKey;

    /** 节点定义 Key */
    @TableField("node_def_key")
    private String nodeDefKey;

    /** 节点名称 */
    @TableField("node_name")
    private String nodeName;

    /**
     * 状态: PENDING/COMPLETED/CANCELED
     *
     * @see com.ai.cloud.workflow.common.enums.TaskStatusEnum
     */
    @TableField("status")
    private String status;

    /** 办理人 ID */
    @TableField("assignee_id")
    private String assigneeId;

    /** 办理人姓名 */
    @TableField("assignee_name")
    private String assigneeName;

    /** 候选人 ID 列表 (逗号分隔) */
    @TableField("candidate_users")
    private String candidateUsers;

    /** 任务创建时间 */
    @TableField("create_time")
    private LocalDateTime createTime;

    /** 签收时间 */
    @TableField("claim_time")
    private LocalDateTime claimTime;

    /** 完成时间 */
    @TableField("finish_time")
    private LocalDateTime finishTime;

    /** 处理耗时 (秒) */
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

    /** 更新时间 */
    @TableField("update_time")
    private LocalDateTime updateTime;

    /** 更新人 ID */
    @TableField("update_user_id")
    private String updateUserId;

    /** 更新人工号 */
    @TableField("update_user_no")
    private String updateUserNo;

    /** 更新人姓名 */
    @TableField("update_user_name")
    private String updateUserName;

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
