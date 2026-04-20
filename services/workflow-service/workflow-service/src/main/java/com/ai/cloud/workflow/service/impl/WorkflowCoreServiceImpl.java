package com.ai.cloud.workflow.service.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.flowable.engine.HistoryService;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.engine.runtime.ProcessInstance;
import org.flowable.task.api.Task;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ai.cloud.workflow.annotation.Trace;
import com.ai.cloud.workflow.api.vo.AddSignerRequest;
import com.ai.cloud.workflow.api.vo.ApproveTaskRequest;
import com.ai.cloud.workflow.api.vo.DelegateTaskRequest;
import com.ai.cloud.workflow.api.vo.JumpProcessRequest;
import com.ai.cloud.workflow.api.vo.RecallProcessRequest;
import com.ai.cloud.workflow.common.exception.WorkflowException;
import com.ai.cloud.workflow.dao.entity.WfProcessInstancesView;
import com.ai.cloud.workflow.service.WorkflowCoreService;
import com.ai.cloud.workflow.util.CosignatureHandler;
import com.ai.cloud.workflow.util.CosignatureHandler.CosignatureResult;
import com.ai.cloud.workflow.util.WorkflowDateConverter;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 工作流核心服务实现类 提供高级流程操作（撤回/委派/加签/跳转/挂起）
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WorkflowCoreServiceImpl implements WorkflowCoreService {
    private final RuntimeService runtimeService;
    private final TaskService taskService;
    private final HistoryService historyService;
    private final CosignatureHandler cosignatureHandler;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recallProcess(RecallProcessRequest request) {

        log.info(
                "开始撤回流程: 实例ID={}, 发起人={}",
                request.getProcessInstanceId(),
                request.getInitiatorId());

        // 1. 验证流程实例存在且由该用户发起
        ProcessInstance instance =
                runtimeService
                        .createProcessInstanceQuery()
                        .processInstanceId(request.getProcessInstanceId())
                        .singleResult();

        if (instance == null) {
            throw new WorkflowException("流程实例不存在或已结束，无法撤回");
        }

        String startUserId = instance.getStartUserId();
        if (startUserId == null || !startUserId.equals(request.getInitiatorId().toString())) {
            throw new WorkflowException("仅发起人可撤回流程");
        }

        // 2. 验证当前节点是否已被处理（若已有非发起人处理过任务，则不可撤回）
        // 简单实现：检查是否有历史任务（除启动外）
        long completedTasks =
                historyService
                        .createHistoricTaskInstanceQuery()
                        .processInstanceId(request.getProcessInstanceId())
                        .finished()
                        .list()
                        .stream()
                        .filter(t -> !startUserId.equals(t.getAssignee()))
                        .count();

        if (completedTasks > 0) {
            throw new WorkflowException("已有其他用户处理过任务，无法撤回");
        }

        // 3. 执行撤回：删除当前实例并重新启动（或跳转回开始节点）
        // 这里采用删除实例的方式，实际业务中可能需要保留记录或跳转
        runtimeService.deleteProcessInstance(
                request.getProcessInstanceId(), "用户撤回: " + request.getReason());
        log.info("流程撤回成功: 实例ID={}", request.getProcessInstanceId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @Trace(operationName = "delegateTask")
    public void delegateTask(DelegateTaskRequest request) {

        log.info("开始委派任务: 任务ID={}, 被委派人={}", request.getTaskId(), request.getDelegateUserId());

        Task task = taskService.createTaskQuery().taskId(request.getTaskId()).singleResult();
        if (task == null) {
            throw new WorkflowException("任务不存在");
        }

        // Flowable 原生支持委派
        taskService.delegateTask(request.getTaskId(), request.getDelegateUserId().toString());
        log.info("任务委派成功: 任务ID={}", request.getTaskId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addSigners(AddSignerRequest request) {

        log.info("开始加签: 任务ID={}, 加签人={}", request.getTaskId(), request.getUserIds());

        Task task = taskService.createTaskQuery().taskId(request.getTaskId()).singleResult();
        if (task == null) {
            throw new WorkflowException("任务不存在");
        }

        String executionId = task.getExecutionId();
        if (executionId == null) {
            throw new WorkflowException("任务未关联执行流，无法加签");
        }

        // 动态添加多实例执行分支
        for (Long userId : request.getUserIds()) {
            Map<String, Object> vars = new HashMap<>();
            vars.put("assignee", userId.toString());
            runtimeService.addMultiInstanceExecution(
                    task.getTaskDefinitionKey(), executionId, vars);
            log.info("已添加加签人: {}", userId);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void jumpProcess(JumpProcessRequest request) {

        log.info(
                "开始跳转流程: 实例ID={}, 从 {} 到 {}",
                request.getProcessInstanceId(),
                request.getCurrentNodeId(),
                request.getTargetNodeId());

        // 使用 Flowable 的 ChangeActivityStateBuilder 进行自由跳转
        runtimeService
                .createChangeActivityStateBuilder()
                .processInstanceId(request.getProcessInstanceId())
                .moveActivityIdTo(request.getCurrentNodeId(), request.getTargetNodeId())
                .changeState();

        log.info("流程跳转成功: 实例ID={}", request.getProcessInstanceId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void suspendProcessInstance(String processInstanceId, String reason) {

        log.info("挂起流程实例: {}", processInstanceId);
        runtimeService.suspendProcessInstanceById(processInstanceId);
        log.info("流程实例已挂起: {}", processInstanceId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void activateProcessInstance(String processInstanceId) {

        log.info("激活流程实例: {}", processInstanceId);
        runtimeService.activateProcessInstanceById(processInstanceId);
        log.info("流程实例已激活: {}", processInstanceId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cosignTask(ApproveTaskRequest request) {

        try {
            log.info("开始会签任务: 任务ID={}, 审批人ID={}", request.getTaskId(), request.getApproverId());

            Task task =
                    taskService
                            .createTaskQuery()
                            .taskId(request.getTaskId())
                            .taskCandidateUser(request.getApproverId().toString())
                            .singleResult();

            if (task == null) {
                throw new WorkflowException("任务不存在或当前用户不是候选人: " + request.getTaskId());
            }

            Map<String, Object> variables =
                    CosignatureHandler.buildCosignatureVariables(
                            request.getApproverId(), request.getComment());
            CosignatureResult result =
                    cosignatureHandler.process(
                            task, request.getApproverId(), request.getComment(), variables);

            log.info(
                    "会签任务处理完成: 任务ID={}, 进度={}/{}",
                    request.getTaskId(),
                    result.getCurrentCount(),
                    result.getRequiredCount());
        } catch (Exception e) {
            log.error("会签任务失败: 任务ID={}, 错误信息={}", request.getTaskId(), e.getMessage(), e);
            throw new WorkflowException("会签任务失败: " + e.getMessage(), e);
        }
    }

    @Override
    public WfProcessInstancesView getProcessInstanceDetail(String processInstanceId) {

        ProcessInstance runningInstance =
                runtimeService
                        .createProcessInstanceQuery()
                        .processInstanceId(processInstanceId)
                        .singleResult();
        if (runningInstance != null) {
            return convertRunningToView(runningInstance);
        }

        org.flowable.engine.history.HistoricProcessInstance historicInstance =
                historyService
                        .createHistoricProcessInstanceQuery()
                        .processInstanceId(processInstanceId)
                        .singleResult();
        if (historicInstance != null) {
            return convertHistoricToView(historicInstance);
        }

        return null;
    }

    @Override
    public Map<String, Object> getProcessVariables(String processInstanceId) {

        return runtimeService.getVariables(processInstanceId);
    }

    @Override
    public void setProcessVariables(String processInstanceId, Map<String, Object> variables) {

        runtimeService.setVariables(processInstanceId, variables);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @Trace(operationName = "transferTask")
    public void transferTask(String taskId, Long targetUserId) {

        log.info("转办任务: 任务ID={}, 目标用户ID={}", taskId, targetUserId);

        Task task = taskService.createTaskQuery().taskId(taskId).singleResult();
        if (task == null) {
            throw new WorkflowException("任务不存在: " + taskId);
        }

        taskService.setAssignee(taskId, targetUserId.toString());
        log.info("任务转办成功: 任务ID={}, 新办理人={}", taskId, targetUserId);
    }

    private WfProcessInstancesView convertRunningToView(ProcessInstance entity) {

        WfProcessInstancesView view = new WfProcessInstancesView();
        view.setProcessInstanceId(entity.getId());
        view.setProcessDefinitionKey(entity.getProcessDefinitionKey());
        view.setBusinessKey(entity.getBusinessKey());
        view.setStartTime(WorkflowDateConverter.toLocalDateTime(entity.getStartTime()));
        view.setStatus("RUNNING");

        Object initiatorId = runtimeService.getVariable(entity.getId(), "initiatorId");
        if (initiatorId != null) {
            try {
                view.setInitiatorId(Long.parseLong(initiatorId.toString()));
            } catch (NumberFormatException e) {
                // 忽略
            }
        }
        Object initiatorName = runtimeService.getVariable(entity.getId(), "initiatorName");
        if (initiatorName != null) {
            view.setInitiatorName(initiatorName.toString());
        }

        List<Task> tasks = taskService.createTaskQuery().processInstanceId(entity.getId()).list();
        if (!tasks.isEmpty()) {
            Task task = tasks.get(0);
            view.setCurrentTaskId(task.getId());
            view.setCurrentTaskName(task.getName());
            view.setCurrentAssigneeIds(task.getAssignee());
        }

        return view;
    }

    private WfProcessInstancesView convertHistoricToView(
            org.flowable.engine.history.HistoricProcessInstance entity) {

        WfProcessInstancesView view = new WfProcessInstancesView();
        view.setProcessInstanceId(entity.getId());
        view.setProcessDefinitionKey(entity.getProcessDefinitionKey());
        view.setBusinessKey(entity.getBusinessKey());
        view.setStartTime(WorkflowDateConverter.toLocalDateTime(entity.getStartTime()));
        view.setEndTime(WorkflowDateConverter.toLocalDateTime(entity.getEndTime()));
        view.setStatus(entity.getEndTime() != null ? "COMPLETED" : "RUNNING");

        if (entity.getStartUserId() != null) {
            try {
                view.setInitiatorId(Long.parseLong(entity.getStartUserId()));
            } catch (NumberFormatException e) {
                // 忽略
            }
        }

        if (entity.getStartTime() != null && entity.getEndTime() != null) {
            long duration = entity.getEndTime().getTime() - entity.getStartTime().getTime();
            view.setDurationSeconds((int) (duration / 1000));
        }

        return view;
    }
}
