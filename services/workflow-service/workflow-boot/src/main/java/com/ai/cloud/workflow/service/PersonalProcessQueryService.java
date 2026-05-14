package com.ai.cloud.workflow.service;

import java.util.List;

import com.ai.cloud.common.core.response.EnhancedResult;
import com.ai.cloud.workflow.api.dto.ProcessInstanceUpdateContext;
import com.ai.cloud.workflow.api.vo.ApprovedQueryRequest;
import com.ai.cloud.workflow.api.vo.ApprovedRecordVO;
import com.ai.cloud.workflow.api.vo.InitiateProcessRequest;
import com.ai.cloud.workflow.api.vo.PendingApprovalVO;
import com.ai.cloud.workflow.api.vo.ProcessInstanceVO;

/**
 * 个人流程查询服务接口 (V2.0 精简版)
 *
 * @author libin
 * @version V2.0.0
 * @since 2026-05-03
 */
public interface PersonalProcessQueryService {

    EnhancedResult<List<ProcessInstanceVO>> queryInitiatedProcesses(
            String userId, String processDefKey, String status, int page, int size);

    EnhancedResult<List<PendingApprovalVO>> queryPendingApprovals(
            String userId, String processDefKey, int page, int size);

    EnhancedResult<List<ApprovedRecordVO>> queryApprovedRecords(ApprovedQueryRequest request);

    void createProcessInstanceView(String processInstanceId, InitiateProcessRequest request);

    void updateProcessInstanceView(String processInstanceId, ProcessInstanceUpdateContext context);
}
