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
 * 催办日志表实体类 对应数据库表 wf_urge_log，记录流程催办操作与防抖控制
 *
 * @author libin
 * @version V2.0.0
 * @since 2026-05-03
 */
@Data
@TableName("wf_urge_log")
public class WfUrgeLog implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键 ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 流程实例 ID */
    @TableField("process_instance_id")
    private String processInstanceId;

    /** 被催办任务 ID */
    @TableField("task_id")
    private String taskId;

    /** 催办人 ID */
    @TableField("urge_user_id")
    private String urgeUserId;

    /** 催办人姓名 */
    @TableField("urge_user_name")
    private String urgeUserName;

    /** 被催办人 ID */
    @TableField("target_user_id")
    private String targetUserId;

    /** 被催办人姓名 */
    @TableField("target_user_name")
    private String targetUserName;

    /** 催办时间 */
    @TableField("urge_time")
    private LocalDateTime urgeTime;

    /** 催办渠道 */
    @TableField("channel")
    private String channel;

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
