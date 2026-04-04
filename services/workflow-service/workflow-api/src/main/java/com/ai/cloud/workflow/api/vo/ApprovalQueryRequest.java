package com.ai.cloud.workflow.api.vo;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 审批查询请求对象
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApprovalQueryRequest {

    private Integer pageNum = 1;

    private Integer pageSize = 10;

    private String processDefinitionKey;

    private String priority; // LOW, MEDIUM, HIGH, URGENT

    private LocalDateTime dueTime;

    private Long tenantId;
}
