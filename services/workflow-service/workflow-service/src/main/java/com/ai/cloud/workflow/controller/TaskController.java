package com.ai.cloud.workflow.controller;

import java.util.List;
import java.util.Map;

import javax.validation.Valid;

import org.springframework.web.bind.annotation.*;

import com.ai.cloud.common.core.controller.BaseController;
import com.ai.cloud.common.core.response.EnhancedResult;
import com.ai.cloud.common.security.util.UserContextHolder;
import com.ai.cloud.workflow.api.annotation.Idempotent;
import com.ai.cloud.workflow.api.vo.ApproveTaskRequest;
import com.ai.cloud.workflow.api.vo.RejectTaskRequest;
import com.ai.cloud.workflow.api.vo.TaskQueryRequest;
import com.ai.cloud.workflow.dao.entity.WfProcessApprovalRecords;
import com.ai.cloud.workflow.service.PersonalProcessQueryService;
import com.ai.cloud.workflow.service.WorkflowCoreService;
import com.ai.cloud.workflow.service.WorkflowQueryService;

import lombok.extern.slf4j.Slf4j;

/**
 * 任务管理控制器 提供待办、已办、任务审批等统一接口
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-03
 */
@Slf4j
@RestController
@RequestMapping("/workflow/tasks")
public class TaskController extends BaseController {

    private final WorkflowCoreService workflowCoreService;
    private final WorkflowQueryService workflowQueryService;
    private final PersonalProcessQueryService personalProcessQueryService;

    public TaskController(
            WorkflowCoreService workflowCoreService,
            WorkflowQueryService workflowQueryService,
            PersonalProcessQueryService personalProcessQueryService) {
        this.workflowCoreService = workflowCoreService;
        this.workflowQueryService = workflowQueryService;
        this.personalProcessQueryService = personalProcessQueryService;
    }

    /** 审批任务 - 同意 */
    @PostMapping("/{taskId}/approve")
    @Idempotent(prefix = "workflow:approve:", expire = 5)
    public EnhancedResult<Void> approveTask(
            @PathVariable String taskId, @RequestBody @Valid ApproveTaskRequest request) {
        request.setTaskId(taskId);
        request.setApproverId(UserContextHolder.getCurrentUserId());
        request.setApproverName(UserContextHolder.getCurrentUsername());

        workflowCoreService.approveTask(request);
        return EnhancedResult.success(null);
    }

    /** 审批任务 - 拒绝 */
    @PostMapping("/{taskId}/reject")
    public EnhancedResult<Void> rejectTask(
            @PathVariable String taskId, @RequestBody @Valid RejectTaskRequest request) {
        request.setTaskId(taskId);
        request.setApproverId(UserContextHolder.getCurrentUserId());
        request.setApproverName(UserContextHolder.getCurrentUsername());

        workflowCoreService.rejectTask(request);
        return EnhancedResult.success(null);
    }

    /** 会签审批 */
    @PostMapping("/{taskId}/cosign")
    public EnhancedResult<Void> cosignTask(
            @PathVariable String taskId, @RequestBody @Valid ApproveTaskRequest request) {
        request.setTaskId(taskId);
        request.setApproverId(UserContextHolder.getCurrentUserId());
        request.setApproverName(UserContextHolder.getCurrentUsername());
        request.setCosignature(true);

        workflowCoreService.cosignTask(request);
        return EnhancedResult.success(null);
    }

    /** 查询待办任务 */
    @GetMapping("/pending")
    public EnhancedResult<List<WfProcessApprovalRecords>> listPendingTasks(
            @RequestParam(required = false) String processDefinitionKey,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Long tenantId) {

        Long userId = UserContextHolder.getCurrentUserId();
        TaskQueryRequest request =
                TaskQueryRequest.builder()
                        .userId(userId)
                        .status(status)
                        .processDefinitionKey(processDefinitionKey)
                        .tenantId(tenantId)
                        .build();

        List<WfProcessApprovalRecords> tasks = workflowQueryService.queryUserTasks(request);
        return EnhancedResult.successPage(tasks, (long) tasks.size(), 1, 10);
    }

    /** 查询已办任务 */
    @GetMapping("/completed")
    public EnhancedResult<List<WfProcessApprovalRecords>> listCompletedTasks(
            @RequestParam(required = false) String processDefinitionKey,
            @RequestParam(required = false) String approvalAction,
            @RequestParam(defaultValue = "1") Long tenantId) {

        Long userId = UserContextHolder.getCurrentUserId();

        // 使用PersonalProcessQueryService查询已办记录
        var req = new com.ai.cloud.workflow.api.vo.ApprovedQueryRequest();
        req.setProcessDefinitionKey(processDefinitionKey);
        req.setApprovalAction(approvalAction);
        req.setTenantId(tenantId);

        var result = personalProcessQueryService.queryApprovedRecords(userId, req);
        // 转换结果
        List<WfProcessApprovalRecords> records =
                result.getData() != null
                        ? result.getData().stream()
                                .map(
                                        vo -> {
                                            WfProcessApprovalRecords record =
                                                    new WfProcessApprovalRecords();
                                            record.setProcessInstanceId(vo.getProcessInstanceId());
                                            record.setNodeName(vo.getNodeName());
                                            record.setApprovalAction(vo.getApprovalAction());
                                            record.setApprovalTime(vo.getApprovalTime());
                                            return record;
                                        })
                                .collect(java.util.stream.Collectors.toList())
                        : java.util.Collections.emptyList();

        return EnhancedResult.successPage(records, (long) records.size(), 1, 10);
    }

    /** 待办任务数量 */
    @GetMapping("/pending/count")
    public EnhancedResult<Long> countPendingTasks(@RequestParam(defaultValue = "1") Long tenantId) {
        Long userId = UserContextHolder.getCurrentUserId();
        Long count = workflowQueryService.countPendingTasks(userId, tenantId);
        return EnhancedResult.success(count);
    }

    /** 转办任务 */
    @PostMapping("/{taskId}/transfer")
    public EnhancedResult<Void> transferTask(
            @PathVariable String taskId, @RequestBody Map<String, Long> transferData) {
        try {
            Long targetUserId = transferData.get("targetUserId");
            if (targetUserId == null) {
                return EnhancedResult.error("目标用户ID不能为空");
            }

            workflowCoreService.transferTask(taskId, targetUserId);
            return EnhancedResult.success(null);
        } catch (Exception e) {
            log.error("转办任务失败", e);
            return EnhancedResult.error("转办任务失败: " + e.getMessage());
        }
    }

    /** 获取任务表单 */
    @GetMapping("/{taskId}/form")
    public EnhancedResult<Object> getTaskForm(@PathVariable String taskId) {
        try {
            // 从 Flowable 获取表单数据
            Object formData = workflowQueryService.getTaskFormData(taskId);
            return EnhancedResult.success(formData);
        } catch (Exception e) {
            log.error("获取任务表单失败", e);
            return EnhancedResult.error("获取任务表单失败: " + e.getMessage());
        }
    }
}
