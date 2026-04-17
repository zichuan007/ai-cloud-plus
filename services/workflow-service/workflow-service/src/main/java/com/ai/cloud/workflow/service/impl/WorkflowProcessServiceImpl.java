package com.ai.cloud.workflow.service.impl;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.flowable.engine.HistoryService;
import org.flowable.engine.ProcessEngine;
import org.flowable.engine.RepositoryService;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.engine.repository.ProcessDefinition;
import org.flowable.task.api.Task;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ai.cloud.workflow.api.vo.ApproveTaskRequest;
import com.ai.cloud.workflow.api.vo.InitiateProcessRequest;
import com.ai.cloud.workflow.api.vo.RejectTaskRequest;
import com.ai.cloud.workflow.api.vo.RollbackProcessRequest;
import com.ai.cloud.workflow.api.vo.TerminateProcessRequest;
import com.ai.cloud.workflow.converter.WorkflowConverter;
import com.ai.cloud.workflow.dao.entity.WfProcessInstancesView;
import com.ai.cloud.workflow.service.PersonalProcessQueryService;
import com.ai.cloud.workflow.service.ProcessModelService;
import com.ai.cloud.workflow.service.WorkflowProcessService;
import com.ai.cloud.workflow.service.WorkflowQueryService;
import com.ai.cloud.workflow.util.CosignatureHandler;
import com.ai.cloud.workflow.util.WorkflowActionRecorder;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 工作流流程服务实现类 纯粹的流程执行器，不关心具体业务变量，只负责启动、审批、流转。 所有业务数据均由调用方（Controller）透传。
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WorkflowProcessServiceImpl implements WorkflowProcessService {

    private static final Logger log = LoggerFactory.getLogger(WorkflowProcessServiceImpl.class);

    private final RuntimeService runtimeService;
    private final TaskService taskService;
    private final RepositoryService repositoryService;
    private final HistoryService historyService;
    private final ProcessEngine processEngine;
    private final ProcessModelService processModelService;
    private final PersonalProcessQueryService personalProcessQueryService;
    private final WorkflowQueryService workflowQueryService;
    private final WorkflowConverter workflowConverter;

    // 共享工具组件
    private final CosignatureHandler cosignatureHandler;
    private final WorkflowActionRecorder actionRecorder;

    // ==================== 统一入口 ====================

    @Override
    @Transactional
    public String startProcess(String processDefinitionKey, InitiateProcessRequest request) {
        // 1. 校验流程定义是否存在
        ProcessDefinition definition =
                repositoryService
                        .createProcessDefinitionQuery()
                        .processDefinitionKey(processDefinitionKey)
                        .latestVersion()
                        .singleResult();

        if (definition == null) {
            throw new RuntimeException("流程定义不存在: " + processDefinitionKey);
        }

        // 2. 构建流程变量
        Map<String, Object> variables = new HashMap<>();

        // 2.1 注入系统级通用变量
        variables.put("initiatorId", request.getInitiatorId());
        variables.put("initiatorName", request.getInitiatorName());
        variables.put("businessKey", request.getBusinessKey());
        variables.put("startTime", LocalDateTime.now());

        // 2.2 透传业务变量（由前端/Controller 传入的表单数据）
        if (request.getVariables() != null) {
            variables.putAll(request.getVariables());
        }
        // 兼容 businessData 字段
        if (request.getBusinessData() instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> bizVars = (Map<String, Object>) request.getBusinessData();
            variables.putAll(bizVars);
        }

        log.info(
                "启动流程: Key={}, 发起人={}, 业务变量数={}",
                processDefinitionKey,
                request.getInitiatorName(),
                variables.size());

        // 3. 启动流程实例
        org.flowable.engine.runtime.ProcessInstance instance =
                runtimeService.startProcessInstanceByKey(
                        processDefinitionKey, request.getBusinessKey(), variables);

        String processInstanceId = instance.getId();
        log.info("流程启动成功: 实例 ID={}", processInstanceId);

        // 4. 记录视图和日志
        personalProcessQueryService.createProcessInstanceView(processInstanceId, request);
        actionRecorder.recordProcessInitiation(processInstanceId, request);

        return processInstanceId;
    }

    @Override
    @Transactional
    public void approveTask(String processDefinitionKey, ApproveTaskRequest request) {

        doApproveTask(request, processDefinitionKey);
    }

    @Override
    @Transactional
    public void rejectTask(String processDefinitionKey, RejectTaskRequest request) {

        doRejectTask(request, processDefinitionKey);
    }

    @Override
    @Transactional
    public void rollbackProcess(String processDefinitionKey, RollbackProcessRequest request) {

        doRollbackProcess(request, processDefinitionKey);
    }

    @Override
    @Transactional
    public void terminateProcess(String processDefinitionKey, TerminateProcessRequest request) {

        doTerminateProcess(request, processDefinitionKey);
    }

    // ==================== 查询方法 ====================

    @Override
    public List<WfProcessInstancesView> getProcessInstances(
            String processDefinitionKey,
            String status,
            Long initiatorId,
            LocalDateTime startTime,
            LocalDateTime endTime,
            Long tenantId) {

        log.debug(
                "查询流程实例: 流程定义={}, 状态={}, 发起人={}, 时间范围=[{},{}], 租户={}",
                processDefinitionKey,
                status,
                initiatorId,
                startTime,
                endTime,
                tenantId);

        return workflowQueryService
                .queryProcessInstances(
                        processDefinitionKey,
                        status,
                        initiatorId,
                        startTime,
                        endTime,
                        null,
                        tenantId)
                .stream()
                .map(workflowConverter::toEntity)
                .collect(Collectors.toList());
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
    public ProcessDefinition getProcessDefinition(String processDefinitionKey) {

        List<ProcessDefinition> definitions =
                repositoryService
                        .createProcessDefinitionQuery()
                        .processDefinitionKey(processDefinitionKey)
                        .latestVersion()
                        .list();

        return definitions.isEmpty() ? null : definitions.get(0);
    }

    @Override
    public List<String> getProcessExecutionPath(String processInstanceId) {

        return runtimeService
                .createExecutionQuery()
                .processInstanceId(processInstanceId)
                .onlyChildExecutions()
                .list()
                .stream()
                .filter(execution -> execution.getActivityId() != null)
                .map(org.flowable.engine.runtime.Execution::getActivityId)
                .distinct()
                .collect(Collectors.toList());
    }

    @Override
    public String getCurrentActivity(String processInstanceId) {

        List<org.flowable.engine.runtime.Execution> executions =
                runtimeService
                        .createExecutionQuery()
                        .processInstanceId(processInstanceId)
                        .onlyChildExecutions()
                        .list();

        return executions.isEmpty() ? null : executions.get(0).getActivityId();
    }

    // ==================== 内部通用方法 ====================

    /** 通用任务审批逻辑 */
    private void doApproveTask(ApproveTaskRequest request, String processDefinitionKey) {
        log.info(
                "审批任务：任务 ID={}, 审批人 ID={}, 流程={}",
                request.getTaskId(),
                request.getApproverId(),
                processDefinitionKey);

        Task task =
                taskService
                        .createTaskQuery()
                        .taskId(request.getTaskId())
                        .taskAssignee(request.getApproverId().toString())
                        .processDefinitionKey(processDefinitionKey)
                        .singleResult();

        if (task == null) {
            throw new RuntimeException(
                    "任务不存在或不属于当前用户，或不是 " + processDefinitionKey + " 流程：" + request.getTaskId());
        }

        Map<String, Object> variables = new HashMap<>();
        variables.put("result", "approve");
        variables.put("approvalComment", request.getComment());
        variables.put("approvalAction", "APPROVE");
        taskService.complete(request.getTaskId(), variables);

        log.info("任务审批完成：任务 ID={}", request.getTaskId());
        actionRecorder.recordTaskApproval(request, "APPROVE");
    }

    /** 通用任务拒绝逻辑 */
    private void doRejectTask(RejectTaskRequest request, String processDefinitionKey) {
        log.info(
                "拒绝任务：任务 ID={}, 拒绝人 ID={}, 流程={}",
                request.getTaskId(),
                request.getApproverId(),
                processDefinitionKey);

        Task task =
                taskService
                        .createTaskQuery()
                        .taskId(request.getTaskId())
                        .taskAssignee(request.getApproverId().toString())
                        .processDefinitionKey(processDefinitionKey)
                        .singleResult();

        if (task == null) {
            throw new RuntimeException(
                    "任务不存在或不属于当前用户，或不是 " + processDefinitionKey + " 流程：" + request.getTaskId());
        }

        Map<String, Object> variables = new HashMap<>();
        variables.put("result", "reject");
        variables.put("approvalComment", request.getComment());
        variables.put("approvalAction", "REJECT");
        taskService.complete(request.getTaskId(), variables);

        log.info("任务拒绝完成：任务 ID={}", request.getTaskId());
        actionRecorder.recordTaskRejection(request);
    }

    /** 通用流程回退逻辑 */
    private void doRollbackProcess(RollbackProcessRequest request, String processDefinitionKey) {
        log.info(
                "回退流程：流程实例 ID={}, 目标节点={}, 流程={}",
                request.getProcessInstanceId(),
                request.getTargetNodeId(),
                processDefinitionKey);

        org.flowable.engine.runtime.ProcessInstance processInstance =
                runtimeService
                        .createProcessInstanceQuery()
                        .processInstanceId(request.getProcessInstanceId())
                        .singleResult();

        if (processInstance == null) {
            throw new RuntimeException("流程实例不存在：" + request.getProcessInstanceId());
        }

        if (processDefinitionKey != null) {
            if (!processInstance.getProcessDefinitionKey().equals(processDefinitionKey)) {
                throw new RuntimeException("流程实例不属于指定流程：" + processDefinitionKey);
            }
        }

        actionRecorder.setRollbackVariables(request);
        actionRecorder.recordRollbackAction(request);
    }

    /** 通用流程终止逻辑 */
    private void doTerminateProcess(TerminateProcessRequest request, String processDefinitionKey) {
        log.info(
                "终止流程：流程实例 ID={}, 原因={}, 流程={}",
                request.getProcessInstanceId(),
                request.getReason(),
                processDefinitionKey);

        org.flowable.engine.runtime.ProcessInstance processInstance =
                runtimeService
                        .createProcessInstanceQuery()
                        .processInstanceId(request.getProcessInstanceId())
                        .singleResult();

        if (processInstance == null) {
            throw new RuntimeException("流程实例不存在：" + request.getProcessInstanceId());
        }

        if (processDefinitionKey != null) {
            if (!processInstance.getProcessDefinitionKey().equals(processDefinitionKey)) {
                throw new RuntimeException("流程实例不属于指定流程：" + processDefinitionKey);
            }
        }

        runtimeService.deleteProcessInstance(request.getProcessInstanceId(), request.getReason());
        log.info("流程终止完成：流程实例 ID={}", request.getProcessInstanceId());
        actionRecorder.recordTerminationAction(request);
    }
}
