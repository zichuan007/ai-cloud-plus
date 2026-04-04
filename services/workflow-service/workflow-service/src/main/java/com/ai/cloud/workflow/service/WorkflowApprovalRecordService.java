package com.ai.cloud.workflow.service;

import java.util.List;

import com.ai.cloud.workflow.api.dto.ApprovalActionContext;
import com.ai.cloud.workflow.dao.entity.WfProcessApprovalRecords;

/**
 * 工作流审批记录服务接口 提供审批记录查询及流程状态更新等业务逻辑
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
public interface WorkflowApprovalRecordService {

    /**
     * 记录审批动作
     *
     * @param context 审批上下文
     */
    void recordApprovalAction(ApprovalActionContext context);

    /**
     * 批量创建审批记录
     *
     * @param contexts 审批上下文列表
     */
    void batchCreateApprovalRecords(List<ApprovalActionContext> contexts);

    /**
     * 根据流程实例ID获取审批记录
     *
     * @param processInstanceId 流程实例ID
     * @return 审批记录列表
     */
    List<WfProcessApprovalRecords> getApprovalRecordsByProcessInstanceId(String processInstanceId);

    /**
     * 根据审批人和流程实例ID获取审批记录
     *
     * @param approverId 审批人ID
     * @param processInstanceId 流程实例ID
     * @return 审批记录列表
     */
    List<WfProcessApprovalRecords> getApprovalRecordsByApprover(
            Long approverId, String processInstanceId);

    /**
     * 获取审批人的待审批记录
     *
     * @param approverId 审批人ID
     * @return 待审批记录列表
     */
    List<WfProcessApprovalRecords> getPendingApprovalRecordsByApprover(Long approverId);

    /**
     * 获取审批人的已审批记录
     *
     * @param approverId 审批人ID
     * @return 已审批记录列表
     */
    List<WfProcessApprovalRecords> getApprovedRecordsByApprover(Long approverId);
}
