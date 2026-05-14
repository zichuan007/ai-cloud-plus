package com.ai.cloud.workflow.service;

import com.ai.cloud.workflow.api.dto.ApprovalActionContext;

/**
 * 审批记录服务接口 (V2.0 精简版)
 *
 * @author libin
 * @version V2.0.0
 * @since 2026-05-03
 */
public interface ApprovalRecordService {
    void recordApprovalAction(ApprovalActionContext context);
}
