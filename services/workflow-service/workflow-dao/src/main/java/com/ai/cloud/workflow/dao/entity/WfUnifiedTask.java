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
 * 统一待办视图表实体类 对应数据库表 wf_unified_task
 *
 * @author libin
 * @version V2.1.0
 * @since 2026-05-04
 */
@Data
@TableName("wf_unified_task")
public class WfUnifiedTask implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键 ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 来源应用编码 */
    @TableField("app_code")
    private String appCode;

    /** 业务系统原始任务 ID */
    @TableField("biz_task_id")
    private String bizTaskId;

    /** 业务类型 (如: LEAVE, EXPENSE, CONTRACT) */
    @TableField("biz_type")
    private String bizType;

    /** 待办标题 */
    @TableField("title")
    private String title;

    /** 待办摘要 (用于列表展示) */
    @TableField("summary")
    private String summary;

    /** 处理人 ID */
    @TableField("assignee_id")
    private String assigneeId;

    /** 处理人姓名 */
    @TableField("assignee_name")
    private String assigneeName;

    /** 状态: PENDING/COMPLETED/CANCELED */
    @TableField("status")
    private String status;

    /** 优先级: LOW/NORMAL/HIGH/URGENT */
    @TableField("priority")
    private String priority;

    /** 业务详情跳转链接 */
    @TableField("biz_detail_url")
    private String bizDetailUrl;

    /** 是否支持快捷审批 (0-否 1-是) */
    @TableField("support_quick_approve")
    private Integer supportQuickApprove;

    /** 期望完成时间 */
    @TableField("due_time")
    private LocalDateTime dueTime;

    /** 任务创建时间 */
    @TableField("create_time")
    private LocalDateTime createTime;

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
