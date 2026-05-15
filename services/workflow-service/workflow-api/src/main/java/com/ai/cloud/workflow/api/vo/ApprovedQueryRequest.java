package com.ai.cloud.workflow.api.vo;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 已审批查询请求对象
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApprovedQueryRequest {

    private Integer pageNum = 1;

    private Integer pageSize = 10;

    /** 操作人 ID，必填，用于过滤当前用户的审批记录 */
    private String operatorId;

    private String approvalAction; // APPROVE, REJECT, REDIRECT, DELEGATE

    private String processDefinitionKey;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private Long tenantId;
}
