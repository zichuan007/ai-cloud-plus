package com.ai.cloud.workflow.service.impl;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.flowable.engine.repository.ProcessDefinition;
import org.flowable.task.api.Task;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import com.ai.cloud.workflow.api.vo.ApproveTaskRequest;
import com.ai.cloud.workflow.api.vo.InitiateProcessRequest;
import com.ai.cloud.workflow.api.vo.RejectTaskRequest;
import com.ai.cloud.workflow.api.vo.RollbackProcessRequest;
import com.ai.cloud.workflow.api.vo.TerminateProcessRequest;
import com.ai.cloud.workflow.common.constant.WorkflowConstants;
import com.ai.cloud.workflow.common.enums.ApprovalActionEnum;
import com.ai.cloud.workflow.common.enums.RejectModeEnum;
import com.ai.cloud.workflow.common.exception.WorkflowException;
import com.ai.cloud.workflow.dao.entity.WfNodeConfig;
import com.ai.cloud.workflow.dao.entity.WfProcessInstance;
import com.ai.cloud.workflow.dao.mapper.WfNodeConfigMapper;
import com.ai.cloud.workflow.dao.mapper.WfProcessInstanceMapper;
import com.ai.cloud.workflow.event.ProcessStartedEvent;
import com.ai.cloud.workflow.event.TaskApprovedEvent;
import com.ai.cloud.workflow.event.TaskRejectedEvent;
import com.ai.cloud.workflow.gateway.ProcessEngineGateway;
import com.ai.cloud.workflow.gateway.dto.HistoricTaskDetail;
import com.ai.cloud.workflow.service.WorkflowProcessService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 工作流流程服务实现类 (V2.1 无魔法值版)
 *
 * @author libin
 * @version V2.1.0
 * @since 2026-05-03
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WorkflowProcessServiceImpl implements WorkflowProcessService {

    private final ProcessEngineGateway gateway;
    private final WfProcessInstanceMapper processInstanceMapper;
    private final WfNodeConfigMapper nodeConfigMapper;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String startProcess(String processDefinitionKey, InitiateProcessRequest request) {
        // 1. 校验流程定义
        ProcessDefinition definition = gateway.getLatestProcessDefinition(processDefinitionKey);
        if (definition == null) {
            throw new WorkflowException("流程定义不存在: " + processDefinitionKey);
        }

        // 2. 构建流程变量
        Map<String, Object> variables = new HashMap<>();
        variables.put(WorkflowConstants.VAR_INITIATOR_ID, request.getInitiatorId().toString());
        variables.put(WorkflowConstants.VAR_INITIATOR_NAME, request.getInitiatorName());
        variables.put(WorkflowConstants.VAR_BUSINESS_KEY, request.getBusinessKey());
        variables.put(WorkflowConstants.VAR_START_TIME, LocalDateTime.now());

        // 3. 启动流程
        String processInstanceId =
                gateway.startProcess(processDefinitionKey, request.getBusinessKey(), variables);
        log.info("流程启动成功: processInstanceId={}", processInstanceId);

        // 4. 发布启动事件 (由监听器记录日志)
        eventPublisher.publishEvent(
                new ProcessStartedEvent(
                        this,
                        processInstanceId,
                        request.getInitiatorId(),
                        request.getInitiatorName(),
                        request.getTenantId()));

        return processInstanceId;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveTask(String processDefinitionKey, ApproveTaskRequest request) {
        // 1. 查询任务
        Task task = gateway.getTaskEntity(request.getTaskId());
        if (task == null) {
            throw new WorkflowException("任务不存在: " + request.getTaskId());
        }

        // 2. 校验权限
        if (!request.getApproverId().toString().equals(task.getAssignee())) {
            throw new WorkflowException("无权操作此任务");
        }

        // 3. 构建流程变量
        Map<String, Object> variables = new HashMap<>();
        variables.put(
                WorkflowConstants.VAR_RESULT, ApprovalActionEnum.APPROVE.getCode().toLowerCase());
        variables.put(WorkflowConstants.VAR_APPROVAL_COMMENT, request.getComment());
        variables.put(WorkflowConstants.VAR_APPROVAL_ACTION, ApprovalActionEnum.APPROVE.getCode());

        // 4. 完成任务
        gateway.completeTask(request.getTaskId(), variables);
        log.info("任务审批通过: taskId={}", request.getTaskId());

        // 5. 发布审批通过事件
        eventPublisher.publishEvent(
                new TaskApprovedEvent(
                        this,
                        task.getId(),
                        task.getProcessInstanceId(),
                        task.getTaskDefinitionKey(),
                        task.getName(),
                        request.getApproverId(),
                        request.getApproverName(),
                        request.getComment(),
                        request.getTenantId()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rejectTask(String processDefinitionKey, RejectTaskRequest request) {
        // 1. 查询任务
        Task task = gateway.getTaskEntity(request.getTaskId());
        if (task == null) {
            throw new WorkflowException("任务不存在: " + request.getTaskId());
        }

        // 2. 校验权限
        if (!request.getApproverId().toString().equals(task.getAssignee())) {
            throw new WorkflowException("无权操作此任务");
        }

        // 3. 查询节点驳回配置
        LambdaQueryWrapper<WfNodeConfig> configQuery = new LambdaQueryWrapper<>();
        configQuery
                .eq(WfNodeConfig::getProcessDefKey, processDefinitionKey)
                .eq(WfNodeConfig::getNodeDefKey, task.getTaskDefinitionKey())
                .eq(WfNodeConfig::getDeleteFlag, WorkflowConstants.FLAG_NORMAL);
        WfNodeConfig config = nodeConfigMapper.selectOne(configQuery);

        String targetNodeId = null;
        if (config != null && config.getRejectMode() != null) {
            RejectModeEnum mode = RejectModeEnum.getByCode(config.getRejectMode());
            if (mode == RejectModeEnum.INITIATOR) {
                targetNodeId = WorkflowConstants.NODE_INITIATOR_REVIEW;
            } else if (mode == RejectModeEnum.PREVIOUS) {
                targetNodeId =
                        findPreviousNode(task.getProcessInstanceId(), task.getTaskDefinitionKey());
            } else if (mode == RejectModeEnum.CUSTOM) {
                targetNodeId = config.getRejectTargetNode();
            }
        }

        // 4. 执行驳回跳转
        if (targetNodeId != null) {
            log.info("执行策略化驳回: taskId={}, targetNode={}", request.getTaskId(), targetNodeId);
            // 设置驳回相关流程变量，确保下一节点能读取驳回信息
            Map<String, Object> rejectVars = new HashMap<>();
            rejectVars.put(
                    WorkflowConstants.VAR_RESULT,
                    ApprovalActionEnum.REJECT.getCode().toLowerCase());
            rejectVars.put(WorkflowConstants.VAR_APPROVAL_COMMENT, request.getComment());
            rejectVars.put(
                    WorkflowConstants.VAR_APPROVAL_ACTION, ApprovalActionEnum.REJECT.getCode());
            gateway.setProcessVariables(task.getProcessInstanceId(), rejectVars);

            gateway.createChangeActivityStateBuilder(task.getProcessInstanceId())
                    .moveActivityIdTo(task.getTaskDefinitionKey(), targetNodeId)
                    .changeState();
        } else {
            log.info("未配置驳回策略，执行默认驳回: taskId={}", request.getTaskId());
            Map<String, Object> variables = new HashMap<>();
            variables.put(
                    WorkflowConstants.VAR_RESULT,
                    ApprovalActionEnum.REJECT.getCode().toLowerCase());
            variables.put(WorkflowConstants.VAR_APPROVAL_COMMENT, request.getComment());
            variables.put(
                    WorkflowConstants.VAR_APPROVAL_ACTION, ApprovalActionEnum.REJECT.getCode());
            gateway.completeTask(request.getTaskId(), variables);
        }

        // 5. 发布驳回事件
        eventPublisher.publishEvent(
                new TaskRejectedEvent(
                        this,
                        task.getId(),
                        task.getProcessInstanceId(),
                        task.getTaskDefinitionKey(),
                        task.getName(),
                        request.getApproverId(),
                        request.getApproverName(),
                        request.getComment(),
                        request.getTenantId()));
    }

    /** 查找上一节点 (基于历史任务) */
    private String findPreviousNode(String processInstanceId, String currentNodeId) {
        List<HistoricTaskDetail> historicTasks =
                gateway.getHistoricTasksByProcessInstanceId(processInstanceId);

        for (HistoricTaskDetail task : historicTasks) {
            if (task.getEndTime() != null && !task.getTaskDefinitionKey().equals(currentNodeId)) {
                return task.getTaskDefinitionKey();
            }
        }
        return null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rollbackProcess(String processDefinitionKey, RollbackProcessRequest request) {
        throw new UnsupportedOperationException("流程回退功能待实现");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void terminateProcess(String processDefinitionKey, TerminateProcessRequest request) {
        gateway.deleteProcessInstance(request.getProcessInstanceId(), request.getReason());
        log.info("流程终止: processInstanceId={}", request.getProcessInstanceId());
    }

    @Override
    public List<WfProcessInstance> getProcessInstances(
            String processDefinitionKey,
            String status,
            Long initiatorId,
            java.time.LocalDateTime startTime,
            java.time.LocalDateTime endTime,
            Long tenantId) {

        LambdaQueryWrapper<WfProcessInstance> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper
                .eq(
                        processDefinitionKey != null,
                        WfProcessInstance::getProcessDefKey,
                        processDefinitionKey)
                .eq(status != null, WfProcessInstance::getStatus, status)
                .eq(initiatorId != null, WfProcessInstance::getInitiatorId, initiatorId.toString())
                .ge(startTime != null, WfProcessInstance::getStartTime, startTime)
                .le(endTime != null, WfProcessInstance::getStartTime, endTime)
                .eq(tenantId != null, WfProcessInstance::getTenantId, tenantId)
                .eq(WfProcessInstance::getDeleteFlag, WorkflowConstants.FLAG_NORMAL)
                .orderByDesc(WfProcessInstance::getStartTime);

        return processInstanceMapper.selectList(queryWrapper);
    }

    @Override
    public Map<String, Object> getProcessVariables(String processInstanceId) {
        return gateway.getProcessVariables(processInstanceId);
    }

    @Override
    public void setProcessVariables(String processInstanceId, Map<String, Object> variables) {
        gateway.setProcessVariables(processInstanceId, variables);
    }

    @Override
    public ProcessDefinition getProcessDefinition(String processDefinitionKey) {
        return gateway.getLatestProcessDefinition(processDefinitionKey);
    }

    @Override
    public List<String> getProcessExecutionPath(String processInstanceId) {
        var executions = gateway.getExecutions(processInstanceId);
        return executions.stream()
                .map(execution -> execution.getActivityId())
                .filter(activityId -> activityId != null)
                .distinct()
                .collect(java.util.stream.Collectors.toList());
    }

    @Override
    public String getCurrentActivity(String processInstanceId) {
        var executions = gateway.getExecutions(processInstanceId);
        if (executions.isEmpty()) {
            return null;
        }
        return executions.get(0).getActivityId();
    }
}
