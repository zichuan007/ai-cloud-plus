package com.ai.cloud.workflow.dao.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 工作流用户流程统计实体类 对应数据库表 wf_user_process_stats，用于存储用户的流程统计数据
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("wf_user_process_stats")
public class WfUserProcessStats implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 用户ID */
    @TableField("user_id")
    private Long userId;

    /** 统计月份（YYYY-MM） */
    @TableField("month_year")
    private String monthYear;

    /** 待审批数量 */
    @TableField("pending_approval_count")
    private Integer pendingApprovalCount;

    /** 已审批数量 */
    @TableField("approved_count")
    private Integer approvedCount;

    /** 发起流程数量 */
    @TableField("initiated_count")
    private Integer initiatedCount;

    /** 完成流程数量 */
    @TableField("completed_count")
    private Integer completedCount;

    /** 被拒绝数量 */
    @TableField("rejected_count")
    private Integer rejectedCount;

    /** 平均处理时间（秒） */
    @TableField("avg_processing_time")
    private Integer avgProcessingTime;

    /** 效率评分 */
    @TableField("efficiency_score")
    private BigDecimal efficiencyScore;

    /** 最后更新时间 */
    @TableField(value = "last_updated", fill = FieldFill.UPDATE)
    private LocalDateTime lastUpdated;

    /** 创建时间 */
    @TableField(value = "created_time", fill = FieldFill.INSERT)
    private LocalDateTime createdTime;

    /** 租户ID */
    @TableField("tenant_id")
    private Long tenantId;
}
