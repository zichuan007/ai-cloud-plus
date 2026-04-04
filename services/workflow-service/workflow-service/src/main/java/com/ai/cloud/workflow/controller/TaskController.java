package com.ai.cloud.workflow.controller;

import java.util.List;

import javax.validation.Valid;

import org.springframework.web.bind.annotation.*;

import com.ai.cloud.common.core.controller.BaseController;
import com.ai.cloud.common.core.response.MultiResponse;
import com.ai.cloud.common.core.response.SingleResponse;
import com.ai.cloud.common.security.util.UserContextHolder;
import com.ai.cloud.workflow.api.vo.ApproveTaskRequest;
import com.ai.cloud.workflow.api.vo.RejectTaskRequest;
import com.ai.cloud.workflow.api.vo.TaskQueryRequest;
import com.ai.cloud.workflow.dao.entity.WfProcessApprovalRecords;
import com.ai.cloud.workflow.service.PersonalProcessQueryService;
import com.ai.cloud.workflow.service.WorkflowCoreService;
import com.ai.cloud.workflow.service.WorkflowQueryService;

/**
 * 任务管理控制器 提供待办、已办、任务审批等统一接口
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-03
 */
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

    /** 审批任务 - 同意 处理用户对任务的同意操作 */
    @PostMapping("/{taskId}/approve")
    public SingleResponse<Void> approveTask(
            @PathVariable String taskId, @RequestBody @Valid ApproveTaskRequest request) {
        request.setTaskId(taskId);
        request.setApproverId(UserContextHolder.getCurrentUserId());
        request.setApproverName(UserContextHolder.getCurrentUsername());

        workflowCoreService.approveTask(request);
        return SingleResponse.success(null);
    }

    /** 审批任务 - 拒绝 处理用户对任务的拒绝操作 */
    @PostMapping("/{taskId}/reject")
    public SingleResponse<Void> rejectTask(
            @PathVariable String taskId, @RequestBody @Valid RejectTaskRequest request) {
        request.setTaskId(taskId);
        request.setApproverId(UserContextHolder.getCurrentUserId());
        request.setApproverName(UserContextHolder.getCurrentUsername());

        workflowCoreService.rejectTask(request);
        return SingleResponse.success(null);
    }

    /** 会签审批 处理多人同时审批同一任务的情况 */
    @PostMapping("/{taskId}/cosign")
    public SingleResponse<Void> cosignTask(
            @PathVariable String taskId, @RequestBody @Valid ApproveTaskRequest request) {
        request.setTaskId(taskId);
        request.setApproverId(UserContextHolder.getCurrentUserId());
        request.setApproverName(UserContextHolder.getCurrentUsername());
        request.setCosignature(true);

        workflowCoreService.cosignTask(request);
        return SingleResponse.success(null);
    }

    /** 查询待办任务 统一接口，通过processDefinitionKey筛选不同模型的任务 */
    @GetMapping("/pending")
    public MultiResponse<WfProcessApprovalRecords> listPendingTasks(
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
        return MultiResponse.success(tasks, (long) tasks.size(), 1, 10);
    }

    /** 查询已办任务 统一接口，通过processDefinitionKey筛选不同模型的任务 */
    @GetMapping("/completed")
    public MultiResponse<WfProcessApprovalRecords> listCompletedTasks(
            @RequestParam(required = false) String processDefinitionKey,
            @RequestParam(required = false) String approvalAction,
            @RequestParam(defaultValue = "1") Long tenantId) {

        Long userId = UserContextHolder.getCurrentUserId();

        // 使用PersonalProcessQueryService查询已办记录
        var request = new com.ai.cloud.workflow.api.vo.ApprovedQueryRequest();
        request.setProcessDefinitionKey(processDefinitionKey);
        request.setApprovalAction(approvalAction);
        request.setTenantId(tenantId);

        var result = personalProcessQueryService.queryApprovedRecords(userId, request);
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

        return MultiResponse.success(
                records, result.getTotal(), result.getSize(), result.getCurrent());
    }

    /** 待办任务数量 获取当前用户的待办任务数量 */
    @GetMapping("/pending/count")
    public SingleResponse<Long> countPendingTasks(@RequestParam(defaultValue = "1") Long tenantId) {
        Long userId = UserContextHolder.getCurrentUserId();
        Long count = workflowQueryService.countPendingTasks(userId, tenantId);
        return SingleResponse.success(count);
    }
}
