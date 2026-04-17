package com.ai.cloud.workflow.controller;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.validation.Valid;

import org.flowable.task.api.Task;
import org.flowable.engine.TaskService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ai.cloud.common.core.controller.BaseController;
import com.ai.cloud.common.core.response.EnhancedResult;
import com.ai.cloud.common.idempotent.annotation.Idempotent;
import com.ai.cloud.common.security.util.UserContextHolder;
import com.ai.cloud.workflow.api.vo.AddSignerRequest;
import com.ai.cloud.workflow.api.vo.ApproveTaskRequest;
import com.ai.cloud.workflow.api.vo.ApprovedQueryRequest;
import com.ai.cloud.workflow.api.vo.ApprovedRecordVO;
import com.ai.cloud.workflow.api.vo.DelegateTaskRequest;
import com.ai.cloud.workflow.api.vo.RejectTaskRequest;
import com.ai.cloud.workflow.api.vo.TaskQueryRequest;
import com.ai.cloud.workflow.api.vo.TaskTransferRequest;
import com.ai.cloud.workflow.api.vo.TaskVO;
import com.ai.cloud.workflow.dao.entity.WfProcessApprovalRecords;
import com.ai.cloud.workflow.service.ApprovalGroupService;
import com.ai.cloud.workflow.service.PersonalProcessQueryService;
import com.ai.cloud.workflow.service.WorkflowCoreService;
import com.ai.cloud.workflow.service.WorkflowProcessService;
import com.ai.cloud.workflow.service.WorkflowQueryService;

import lombok.extern.slf4j.Slf4j;

/**
 * 任务管理控制器 提供待办、已办、任务审批等统一接口
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-03
 */
@RestController
@RequestMapping("/workflow/tasks")
@Slf4j
public class TaskController extends BaseController {
    private final WorkflowCoreService workflowCoreService;
    private final WorkflowProcessService workflowProcessService;
    private final WorkflowQueryService workflowQueryService;
    private final PersonalProcessQueryService personalProcessQueryService;
    private final TaskService taskService;
    private final ApprovalGroupService approvalGroupService;

    public TaskController(
            WorkflowCoreService workflowCoreService,
            WorkflowProcessService workflowProcessService,
            WorkflowQueryService workflowQueryService,
            PersonalProcessQueryService personalProcessQueryService,
            TaskService taskService,
            ApprovalGroupService approvalGroupService) {

        this.workflowCoreService = workflowCoreService;
        this.workflowProcessService = workflowProcessService;
        this.workflowQueryService = workflowQueryService;
        this.personalProcessQueryService = personalProcessQueryService;
        this.taskService = taskService;
        this.approvalGroupService = approvalGroupService;
    }

    /**
     * 审批任务 - 同意
     *
     * @param taskId 任务ID
     * @param request 审批请求
     */
    @PostMapping("/{taskId}/approve")
    @Idempotent(prefix = "workflow:approve:", expire = 5)
    public EnhancedResult<Void> approveTask(
            @PathVariable String taskId, @RequestBody @Valid ApproveTaskRequest request) {

        request.setTaskId(taskId);
        request.setApproverId(UserContextHolder.getCurrentUserId());
        request.setApproverName(UserContextHolder.getCurrentUsername());

        // 使用统一审批入口
        workflowProcessService.approveTask(request.getProcessDefinitionKey(), request);
        return EnhancedResult.success(null);
    }

    /**
     * 审批任务 - 拒绝
     *
     * @param taskId 任务ID
     * @param request 拒绝请求
     */
    @PostMapping("/{taskId}/reject")
    public EnhancedResult<Void> rejectTask(
            @PathVariable String taskId, @RequestBody @Valid RejectTaskRequest request) {

        request.setTaskId(taskId);
        request.setApproverId(UserContextHolder.getCurrentUserId());
        request.setApproverName(UserContextHolder.getCurrentUsername());

        // 使用统一拒绝入口
        workflowProcessService.rejectTask(request.getProcessDefinitionKey(), request);
        return EnhancedResult.success(null);
    }

    /**
     * 会签审批
     *
     * @param taskId 任务ID
     * @param request 审批请求
     * @return EnhancedResult<Void> 审批结果
     * @author libin
     * @date 2026-04-17 00:00
     */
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

    /**
     * 查询待办任务
     *
     * @param processDefinitionKey 流程定义KEY
     * @param status 状态
     * @param tenantId 租户ID
     * @param pageNum 页码
     * @param pageSize 每页条数
     */
    @GetMapping("/pending")
    public EnhancedResult<List<WfProcessApprovalRecords>> listPendingTasks(
            @RequestParam(required = false) String processDefinitionKey,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Long tenantId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {

        Long userId = UserContextHolder.getCurrentUserId();
        TaskQueryRequest request =
                TaskQueryRequest.builder()
                        .userId(userId)
                        .status(status)
                        .processDefinitionKey(processDefinitionKey)
                        .tenantId(tenantId)
                        .build();

        List<WfProcessApprovalRecords> tasks = workflowQueryService.queryUserTasks(request);
        return EnhancedResult.successPage(tasks, (long) tasks.size(), pageNum, pageSize);
    }

    /**
     * 查询已办任务
     *
     * @param processDefinitionKey 流程定义KEY
     * @param approvalAction 审批动作
     * @param tenantId 租户ID
     * @param pageNum 页码
     * @param pageSize 每页条数
     */
    @GetMapping("/completed")
    public EnhancedResult<List<WfProcessApprovalRecords>> listCompletedTasks(
            @RequestParam(required = false) String processDefinitionKey,
            @RequestParam(required = false) String approvalAction,
            @RequestParam(defaultValue = "1") Long tenantId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {

        Long userId = UserContextHolder.getCurrentUserId();

        ApprovedQueryRequest req = new ApprovedQueryRequest();
        req.setProcessDefinitionKey(processDefinitionKey);
        req.setApprovalAction(approvalAction);
        req.setTenantId(tenantId);

        EnhancedResult<List<ApprovedRecordVO>> result =
                personalProcessQueryService.queryApprovedRecords(userId, req);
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
                                .collect(Collectors.toList())
                        : Collections.emptyList();

        return EnhancedResult.successPage(records, (long) records.size(), pageNum, pageSize);
    }

    /**
     * 待办任务数量
     *
     * @param tenantId 租户ID
     * @return EnhancedResult<Long> 待办任务数量
     * @author libin
     * @date 2026-04-17 00:00
     */
    @GetMapping("/pending/count")
    public EnhancedResult<Long> countPendingTasks(@RequestParam(defaultValue = "1") Long tenantId) {

        Long userId = UserContextHolder.getCurrentUserId();
        Long count = workflowQueryService.countPendingTasks(userId, tenantId);
        return EnhancedResult.success(count);
    }

    /**
     * 转办任务
     *
     * @param taskId 任务ID
     * @param request 转办请求
     */
    @PostMapping("/{taskId}/transfer")
    public EnhancedResult<Void> transferTask(
            @PathVariable String taskId, @RequestBody @Valid TaskTransferRequest request) {

        try {
            workflowCoreService.transferTask(taskId, request.getTargetUserId());
            return EnhancedResult.success(null);
        } catch (Exception e) {
            log.error("转办任务失败", e);
            return EnhancedResult.error("转办任务失败: " + e.getMessage());
        }
    }

    /**
     * 委派任务
     *
     * @param taskId 任务ID
     * @param request 委派请求
     */
    @PostMapping("/{taskId}/delegate")
    public EnhancedResult<Void> delegateTask(
            @PathVariable String taskId, @RequestBody @Valid DelegateTaskRequest request) {

        try {
            request.setTaskId(taskId);
            workflowCoreService.delegateTask(request);
            return EnhancedResult.success(null);
        } catch (Exception e) {
            log.error("委派任务失败", e);
            return EnhancedResult.error("委派任务失败: " + e.getMessage());
        }
    }

    /**
     * 加签
     *
     * @param taskId 任务ID
     * @param request 加签请求
     */
    @PostMapping("/{taskId}/add-signers")
    public EnhancedResult<Void> addSigners(
            @PathVariable String taskId, @RequestBody @Valid AddSignerRequest request) {

        try {
            request.setTaskId(taskId);
            workflowCoreService.addSigners(request);
            return EnhancedResult.success(null);
        } catch (Exception e) {
            log.error("加签失败", e);
            return EnhancedResult.error("加签失败: " + e.getMessage());
        }
    }

    /**
     * 获取任务表单
     *
     * @param taskId 任务ID
     * @return EnhancedResult<Object> 表单数据
     * @author libin
     * @date 2026-04-17 00:00
     */
    @GetMapping("/{taskId}/form")
    public EnhancedResult<Object> getTaskForm(@PathVariable String taskId) {

        try {
            Object formData = workflowQueryService.getTaskFormData(taskId);
            return EnhancedResult.success(formData);
        } catch (Exception e) {
            log.error("获取任务表单失败", e);
            return EnhancedResult.error("获取任务表单失败: " + e.getMessage());
        }
    }

    /**
     * 查询组待办任务 (候选任务池)
     *
     * @param tenantId 租户ID
     * @return EnhancedResult<List<TaskVO>> 组待办任务列表
     * @author libin
     * @date 2026-04-17 00:00
     */
    @GetMapping("/group-todo")
    public EnhancedResult<List<TaskVO>> queryGroupTasks(
            @RequestParam(defaultValue = "1") Long tenantId) {

        Long userId = UserContextHolder.getCurrentUserId();
        List<String> groupIds = approvalGroupService.getUserGroupIds(userId);

        if (groupIds.isEmpty()) {
            return EnhancedResult.successPage(Collections.emptyList(), 0L, 1, 10);
        }

        List<Task> tasks =
                taskService
                        .createTaskQuery()
                        .taskCandidateGroupIn(groupIds)
                        .taskTenantId(String.valueOf(tenantId))
                        .orderByTaskCreateTime()
                        .desc()
                        .list();

        List<TaskVO> voList =
                tasks.stream()
                        .map(
                                t -> {
                                    TaskVO vo = new TaskVO();
                                    vo.setId(t.getId());
                                    vo.setName(t.getName());
                                    vo.setAssignee(t.getAssignee());
                                    vo.setCreateTime(t.getCreateTime());
                                    vo.setIsGroupTask(t.getAssignee() == null);
                                    return vo;
                                })
                        .collect(Collectors.toList());

        return EnhancedResult.successPage(voList, (long) voList.size(), 1, 10);
    }

    /**
     * 签收任务 (Claim)
     *
     * @param taskId 任务ID
     * @return EnhancedResult<Void> 签收结果
     * @author libin
     * @date 2026-04-17 00:00
     */
    @PostMapping("/{taskId}/claim")
    public EnhancedResult<Void> claimTask(@PathVariable String taskId) {

        Long userId = UserContextHolder.getCurrentUserId();
        taskService.claim(taskId, String.valueOf(userId));
        return EnhancedResult.success(null);
    }

    /**
     * 退回任务到组池 (Unclaim)
     *
     * @param taskId 任务ID
     * @return EnhancedResult<Void> 退回结果
     * @author libin
     * @date 2026-04-17 00:00
     */
    @PostMapping("/{taskId}/unclaim")
    public EnhancedResult<Void> unclaimTask(@PathVariable String taskId) {

        taskService.unclaim(taskId);
        return EnhancedResult.success(null);
    }

    /**
     * 一键审批 (自动签收 + 完成)
     *
     * @param taskId 任务ID
     * @param variables 流程变量（可选）
     * @return EnhancedResult<Void> 审批结果
     * @author libin
     * @date 2026-04-17 00:00
     */
    @PostMapping("/{taskId}/approve-one-click")
    public EnhancedResult<Void> approveOneClick(
            @PathVariable String taskId,
            @RequestBody(required = false) Map<String, Object> variables) {

        Long userId = UserContextHolder.getCurrentUserId();
        Task task =
                taskService.createTaskQuery().taskId(taskId).singleResult();

        if (task == null) {
            return EnhancedResult.error("任务不存在");
        }

        if (task.getAssignee() == null) {
            taskService.claim(taskId, String.valueOf(userId));
        } else if (!String.valueOf(userId).equals(task.getAssignee())) {
            return EnhancedResult.error("该任务已被他人签收，无法审批");
        }

        taskService.complete(taskId, variables != null ? variables : new HashMap<>());
        return EnhancedResult.success(null);
    }
}
