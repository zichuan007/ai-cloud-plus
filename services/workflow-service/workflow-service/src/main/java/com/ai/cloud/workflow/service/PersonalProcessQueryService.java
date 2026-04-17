package com.ai.cloud.workflow.service;

import java.util.List;

import com.ai.cloud.common.core.response.EnhancedResult;
import com.ai.cloud.workflow.api.dto.ProcessInstanceUpdateContext;
import com.ai.cloud.workflow.api.vo.ApprovalLogVO;
import com.ai.cloud.workflow.api.vo.ApprovalQueryRequest;
import com.ai.cloud.workflow.api.vo.ApprovedCountRequest;
import com.ai.cloud.workflow.api.vo.ApprovedQueryRequest;
import com.ai.cloud.workflow.api.vo.ApprovedRecordVO;
import com.ai.cloud.workflow.api.vo.InitiateProcessRequest;
import com.ai.cloud.workflow.api.vo.PendingApprovalVO;
import com.ai.cloud.workflow.api.vo.ProcessInstanceDetailVO;
import com.ai.cloud.workflow.api.vo.ProcessInstanceVO;
import com.ai.cloud.workflow.api.vo.ProcessQueryRequest;
import com.ai.cloud.workflow.api.vo.UserProcessStatsVO;

/**
 * 个人流程查询服务接口 提供个人待办、已办、流程记录查询等业务逻辑
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
public interface PersonalProcessQueryService {

    /**
     * 查询我发起的流程
     *
     * @param userId 用户ID
     * @param request 查询请求
     * @return 流程实例列表
     */
    EnhancedResult<List<ProcessInstanceVO>> queryInitiatedProcesses(
            Long userId, ProcessQueryRequest request);

    /**
     * 查询待审批列表
     *
     * @param userId 用户ID
     * @param request 查询请求
     * @return 待审批列表
     */
    EnhancedResult<List<PendingApprovalVO>> queryPendingApprovals(
            Long userId, ApprovalQueryRequest request);

    /**
     * 查询已审批记录
     *
     * @param userId 用户ID
     * @param request 查询请求
     * @return 已审批记录列表
     */
    EnhancedResult<List<ApprovedRecordVO>> queryApprovedRecords(
            Long userId, ApprovedQueryRequest request);

    /**
     * 统计待审批数量
     *
     * @param userId 用户ID
     * @param tenantId 租户ID
     * @return 待审批数量
     */
    Long countPendingApprovals(Long userId, Long tenantId);

    /**
     * 统计已审批数量
     *
     * @param userId 用户ID
     * @param request 查询请求
     * @return 已审批数量
     */
    Long countApprovedRecords(Long userId, ApprovedCountRequest request);

    /**
     * 获取审批日志
     *
     * @param processInstanceId 流程实例ID
     * @param tenantId 租户ID
     * @return 审批日志列表
     */
    List<ApprovalLogVO> getApprovalLogs(String processInstanceId, Long tenantId);

    /**
     * 获取用户流程统计数据
     *
     * @param userId 用户ID
     * @param monthYear 月份（yyyy-MM格式）
     * @param tenantId 租户ID
     * @return 用户流程统计数据
     */
    UserProcessStatsVO getUserProcessStats(Long userId, String monthYear, Long tenantId);

    /**
     * 获取流程实例详情
     *
     * @param processInstanceId 流程实例ID
     * @param userId 用户ID
     * @param tenantId 租户ID
     * @return 流程实例详情
     */
    ProcessInstanceDetailVO getProcessInstanceDetail(
            String processInstanceId, Long userId, Long tenantId);

    /**
     * 创建流程实例视图记录
     *
     * @param processInstanceId 流程实例ID
     * @param request 启动流程请求
     */
    void createProcessInstanceView(String processInstanceId, InitiateProcessRequest request);

    /**
     * 更新流程实例视图
     *
     * @param processInstanceId 流程实例ID
     * @param context 更新上下文
     */
    void updateProcessInstanceView(
            String processInstanceId,
            ProcessInstanceUpdateContext context);
}
