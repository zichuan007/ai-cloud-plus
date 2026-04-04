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
 * @since 2026-04-02 01:20
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProcessStatsVO {

    private Long userId;

    private String monthYear; // YYYY-MM

    private Long pendingApprovalCount;

    private Long approvedCount;

    private Long initiatedCount;

    private Long completedCount;

    private Long rejectedCount;

    private Integer avgProcessingTime;

    private BigDecimal efficiencyScore;

    private LocalDateTime lastUpdated;
}
