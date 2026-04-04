package com.ai.cloud.workflow.controller;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ai.cloud.common.core.controller.BaseController;
import com.ai.cloud.common.core.response.MultiResponse;
import com.ai.cloud.common.core.response.SingleResponse;
import com.ai.cloud.common.security.util.UserContextHolder;
import com.ai.cloud.workflow.api.vo.ApprovalLogVO;
import com.ai.cloud.workflow.api.vo.ProcessInstanceDetailVO;
import com.ai.cloud.workflow.api.vo.ProcessInstanceVO;
import com.ai.cloud.workflow.api.vo.ProcessQueryRequest;
import com.ai.cloud.workflow.api.vo.UserProcessStatsVO;
import com.ai.cloud.workflow.dao.entity.WfProcessApprovalRecords;
import com.ai.cloud.workflow.service.PersonalProcessQueryService;
import com.ai.cloud.workflow.service.WorkflowQueryService;

/**
 * 流程历史控制器 提供我发起的流程、审批历史、用户统计等接口
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-03
 */
@RestController
@RequestMapping("/workflow/history")
public class ProcessHistoryController extends BaseController {

    private final PersonalProcessQueryService personalProcessQueryService;
    private final WorkflowQueryService workflowQueryService;

    public ProcessHistoryController(
            PersonalProcessQueryService personalProcessQueryService,
            WorkflowQueryService workflowQueryService) {

        this.personalProcessQueryService = personalProcessQueryService;
        this.workflowQueryService = workflowQueryService;
    }

    /** 我发起的流程 查询当前用户发起的所有流程实例 */
    @GetMapping("/instances")
    public MultiResponse<ProcessInstanceVO> listMyInitiatedProcesses(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String processDefinitionKey,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
                    LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
                    LocalDateTime endTime,
            @RequestParam(defaultValue = "1") Long tenantId) {

        Long userId = UserContextHolder.getCurrentUserId();
        ProcessQueryRequest request =
                ProcessQueryRequest.builder()
                        .pageNum(pageNum)
                        .pageSize(pageSize)
                        .processDefinitionKey(processDefinitionKey)
                        .status(status)
                        .startTime(startTime)
                        .endTime(endTime)
                        .tenantId(tenantId)
                        .build();

        return personalProcessQueryService.queryInitiatedProcesses(userId, request);
    }

    /** 查询审批历史 查询指定流程实例的审批历史记录 */
    @GetMapping("/{instanceId}")
    public MultiResponse<ApprovalLogVO> listApprovalHistory(
            @PathVariable String instanceId, @RequestParam(defaultValue = "1") Long tenantId) {

        List<ApprovalLogVO> approvalLogs =
                personalProcessQueryService.getApprovalLogs(instanceId, tenantId);
        return MultiResponse.success(approvalLogs, (long) approvalLogs.size(), 1, 10);
    }

    /** 用户流程统计 获取当前用户的流程统计数据 */
    @GetMapping("/statistics/user")
    public SingleResponse<UserProcessStatsVO> getUserProcessStats(
            @RequestParam(required = false) String monthYear,
            @RequestParam(defaultValue = "1") Long tenantId) {

        Long userId = UserContextHolder.getCurrentUserId();
        UserProcessStatsVO stats =
                personalProcessQueryService.getUserProcessStats(userId, monthYear, tenantId);
        return SingleResponse.success(stats);
    }

    /** 查询流程实例详情（历史） 获取指定流程实例的详细信息 */
    @GetMapping("/instance/{processInstanceId}")
    public SingleResponse<ProcessInstanceDetailVO> getProcessInstanceDetail(
            @PathVariable String processInstanceId,
            @RequestParam(defaultValue = "1") Long tenantId) {

        Long userId = UserContextHolder.getCurrentUserId();
        ProcessInstanceDetailVO detail =
                personalProcessQueryService.getProcessInstanceDetail(
                        processInstanceId, userId, tenantId);
        return SingleResponse.success(detail);
    }

    /** 查询审批历史记录（简化版） 返回审批记录列表 */
    @GetMapping("/instance/{processInstanceId}/records")
    public MultiResponse<WfProcessApprovalRecords> listApprovalRecords(
            @PathVariable String processInstanceId,
            @RequestParam(defaultValue = "1") Long tenantId) {

        List<WfProcessApprovalRecords> approvalHistory =
                workflowQueryService.queryApprovalHistory(processInstanceId, tenantId);

        return MultiResponse.success(approvalHistory, (long) approvalHistory.size(), 1, 10);
    }
}
