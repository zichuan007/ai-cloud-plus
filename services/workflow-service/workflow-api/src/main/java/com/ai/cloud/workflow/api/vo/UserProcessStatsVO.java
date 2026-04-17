package com.ai.cloud.workflow.api.vo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户流程统计值对象
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-17 00:00
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProcessStatsVO {

    /** 用户唯一标识ID */
    private Long userId;

    /** 统计年月 (格式: YYYY-MM) */
    private String monthYear;

    /** 待审批流程数量 */
    private Long pendingApprovalCount;

    /** 已审批流程数量 */
    private Long approvedCount;

    /** 已发起流程数量 */
    private Long initiatedCount;

    /** 已完成流程数量 */
    private Long completedCount;

    /** 被驳回流程数量 */
    private Long rejectedCount;

    /** 平均处理时间(秒) */
    private Integer avgProcessingTime;

    /** 效率评分 */
    private BigDecimal efficiencyScore;

    /** 最后更新时间 */
    private LocalDateTime lastUpdated;
}
