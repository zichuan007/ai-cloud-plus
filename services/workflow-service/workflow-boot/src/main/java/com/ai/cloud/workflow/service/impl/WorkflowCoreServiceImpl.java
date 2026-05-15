package com.ai.cloud.workflow.service.impl;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.flowable.engine.runtime.ProcessInstance;
import org.flowable.task.api.Task;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import com.ai.cloud.workflow.api.vo.AddSignerRequest;
import com.ai.cloud.workflow.api.vo.ApproveTaskRequest;
import com.ai.cloud.workflow.api.vo.DelegateTaskRequest;
import com.ai.cloud.workflow.api.vo.JumpProcessRequest;
import com.ai.cloud.workflow.api.vo.RecallProcessRequest;
import com.ai.cloud.workflow.common.constant.WorkflowConstants;
import com.ai.cloud.workflow.common.enums.ApprovalActionEnum;
import com.ai.cloud.workflow.common.exception.WorkflowException;
import com.ai.cloud.workflow.dao.entity.WfCcRecord;
import com.ai.cloud.workflow.dao.entity.WfProcessInstance;
import com.ai.cloud.workflow.dao.entity.WfUrgeLog;
import com.ai.cloud.workflow.dao.mapper.WfCcRecordMapper;
import com.ai.cloud.workflow.dao.mapper.WfProcessInstanceMapper;
import com.ai.cloud.workflow.dao.mapper.WfUrgeLogMapper;
import com.ai.cloud.workflow.event.ProcessRecalledEvent;
import com.ai.cloud.workflow.event.TaskDelegatedEvent;
import com.ai.cloud.workflow.event.TaskRetrievedEvent;
import com.ai.cloud.workflow.event.TaskSignedEvent;
import com.ai.cloud.workflow.event.TaskTransferredEvent;
import com.ai.cloud.workflow.gateway.ProcessEngineGateway;
import com.ai.cloud.workflow.service.WorkflowCoreService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 工作流核心服务实现类 (V2.1 无魔法值版)
 *
 * @author libin
 * @version V2.1.0
 * @since 2026-05-03
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WorkflowCoreServiceImpl implements WorkflowCoreService {

    private final ProcessEngineGateway gateway;
    private final WfProcessInstanceMapper processInstanceMapper;
    private final WfUrgeLogMapper urgeLogMapper;
    private final WfCcRecordMapper ccRecordMapper;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recallProcess(RecallProcessRequest request) {
        ProcessInstance instance =
                gateway.getRunningProcessInstance(request.getProcessInstanceId());
        if (instance == null) {
            throw new WorkflowException("流程实例不存在或已结束");
        }

        if (!request.getInitiatorId().toString().equals(instance.getStartUserId())) {
            throw new WorkflowException("仅发起人可撤回流程");
        }

        var historicTasks =
                gateway.getHistoricTasksByProcessInstanceId(request.getProcessInstanceId());
        long nonInitiatorTasks =
                historicTasks.stream()
                        .filter(
                                t ->
                                        t.getAssignee() != null
                                                && !request.getInitiatorId()
                                                        .toString()
                                                        .equals(t.getAssignee()))
                        .count();

        if (nonInitiatorTasks > 0) {
            throw new WorkflowException("已有其他用户处理过任务，无法撤回");
        }

        gateway.deleteProcessInstance(
                request.getProcessInstanceId(), "用户撤回: " + request.getReason());
        log.info("流程撤回成功: processInstanceId={}", request.getProcessInstanceId());

        eventPublisher.publishEvent(
                new ProcessRecalledEvent(
                        this,
                        request.getProcessInstanceId(),
                        request.getInitiatorId(),
                        request.getReason()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delegateTask(DelegateTaskRequest request) {
        Task task = gateway.getTaskEntity(request.getTaskId());
        if (task == null) {
            throw new WorkflowException("任务不存在: " + request.getTaskId());
        }

        gateway.delegateTask(request.getTaskId(), request.getDelegateUserId().toString());
        log.info(
                "任务委派成功: taskId={}, delegateUserId={}",
                request.getTaskId(),
                request.getDelegateUserId());

        Long originalAssigneeId =
                task.getAssignee() != null ? Long.valueOf(task.getAssignee()) : null;
        eventPublisher.publishEvent(
                new TaskDelegatedEvent(
                        this,
                        task.getId(),
                        task.getProcessInstanceId(),
                        task.getTaskDefinitionKey(),
                        task.getName(),
                        originalAssigneeId,
                        request.getDelegateUserId()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addSigners(AddSignerRequest request) {
        Task task = gateway.getTaskEntity(request.getTaskId());
        if (task == null) {
            throw new WorkflowException("任务不存在: " + request.getTaskId());
        }

        String executionId = task.getExecutionId();
        if (executionId == null) {
            throw new WorkflowException("任务未关联执行流，无法加签");
        }

        for (Long userId : request.getUserIds()) {
            Map<String, Object> vars = new HashMap<>();
            vars.put(WorkflowConstants.VAR_ASSIGNEE, userId.toString());
            gateway.addMultiInstanceExecution(task.getTaskDefinitionKey(), executionId, vars);
            log.info("已添加加签人: {}", userId);
        }

        Long signAssigneeId = task.getAssignee() != null ? Long.valueOf(task.getAssignee()) : null;
        eventPublisher.publishEvent(
                new TaskSignedEvent(
                        this,
                        task.getId(),
                        task.getProcessInstanceId(),
                        task.getTaskDefinitionKey(),
                        task.getName(),
                        signAssigneeId,
                        request.getUserIds()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void jumpProcess(JumpProcessRequest request) {
        ProcessInstance instance =
                gateway.getRunningProcessInstance(request.getProcessInstanceId());
        if (instance == null) {
            throw new WorkflowException("流程实例不存在或已结束");
        }

        gateway.createChangeActivityStateBuilder(request.getProcessInstanceId())
                .moveActivityIdTo(request.getCurrentNodeId(), request.getTargetNodeId())
                .changeState();

        log.info(
                "流程跳转成功: processInstanceId={}, from={}, to={}",
                request.getProcessInstanceId(),
                request.getCurrentNodeId(),
                request.getTargetNodeId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void suspendProcessInstance(String processInstanceId, String reason) {
        gateway.suspendProcessInstance(processInstanceId);
        log.info("流程挂起: processInstanceId={}", processInstanceId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void activateProcessInstance(String processInstanceId) {
        gateway.activateProcessInstance(processInstanceId);
        log.info("流程激活: processInstanceId={}", processInstanceId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cosignTask(ApproveTaskRequest request) {
        Task task = gateway.getTaskEntity(request.getTaskId());
        if (task == null) {
            throw new WorkflowException("任务不存在: " + request.getTaskId());
        }

        String processInstanceId = task.getProcessInstanceId();
        Integer cosignatureCount =
                (Integer)
                        gateway.getProcessVariable(
                                processInstanceId, WorkflowConstants.VAR_COSIGNATURE_COUNT);
        if (cosignatureCount == null) {
            cosignatureCount = 1;
        } else {
            cosignatureCount++;
        }

        gateway.setProcessVariable(
                processInstanceId, WorkflowConstants.VAR_COSIGNATURE_COUNT, cosignatureCount);

        Integer requiredSignatures =
                (Integer)
                        gateway.getProcessVariable(
                                processInstanceId, WorkflowConstants.VAR_REQUIRED_SIGNATURES);
        if (requiredSignatures == null) {
            requiredSignatures = 1;
        }

        boolean isComplete = cosignatureCount >= requiredSignatures;
        if (isComplete) {
            Map<String, Object> variables = new HashMap<>();
            variables.put(WorkflowConstants.VAR_COSIGNATURE_COMPLETE, true);
            variables.put(
                    WorkflowConstants.VAR_RESULT,
                    ApprovalActionEnum.APPROVE.getCode().toLowerCase());
            gateway.completeTask(request.getTaskId(), variables);
            log.info("会签任务完成: taskId={}", request.getTaskId());
        } else {
            log.info(
                    "会签任务待续: taskId={}, 当前{}/总共{}",
                    request.getTaskId(),
                    cosignatureCount,
                    requiredSignatures);
        }
    }

    @Override
    public WfProcessInstance getProcessInstanceDetail(String processInstanceId) {
        LambdaQueryWrapper<WfProcessInstance> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper
                .eq(WfProcessInstance::getProcessInstanceId, processInstanceId)
                .eq(WfProcessInstance::getDeleteFlag, WorkflowConstants.FLAG_NORMAL);
        return processInstanceMapper.selectOne(queryWrapper);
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
    @Transactional(rollbackFor = Exception.class)
    public void transferTask(String taskId, Long targetUserId) {
        Task task = gateway.getTaskEntity(taskId);
        if (task == null) {
            throw new WorkflowException("任务不存在: " + taskId);
        }

        gateway.setAssignee(taskId, targetUserId.toString());
        log.info("任务转办成功: taskId={}, targetUserId={}", taskId, targetUserId);

        Long transferAssigneeId =
                task.getAssignee() != null ? Long.valueOf(task.getAssignee()) : null;
        eventPublisher.publishEvent(
                new TaskTransferredEvent(
                        this,
                        task.getId(),
                        task.getProcessInstanceId(),
                        task.getTaskDefinitionKey(),
                        task.getName(),
                        transferAssigneeId,
                        targetUserId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void retrieveTask(String taskId, Long userId) {
        Task currentTask = gateway.getTaskEntity(taskId);
        if (currentTask == null) {
            throw new WorkflowException("任务不存在: " + taskId);
        }

        String previousNodeId =
                findPreviousNodeForRetrieve(currentTask.getProcessInstanceId(), taskId);
        if (previousNodeId == null) {
            throw new WorkflowException("无法找到上一节点，无法拿回");
        }

        log.info("执行拿回操作: taskId={}, previousNodeId={}", taskId, previousNodeId);
        gateway.createChangeActivityStateBuilder(currentTask.getProcessInstanceId())
                .moveActivityIdTo(currentTask.getTaskDefinitionKey(), previousNodeId)
                .changeState();

        eventPublisher.publishEvent(
                new TaskRetrievedEvent(
                        this,
                        currentTask.getId(),
                        currentTask.getProcessInstanceId(),
                        currentTask.getTaskDefinitionKey(),
                        currentTask.getName(),
                        userId));
    }

    private String findPreviousNodeForRetrieve(String processInstanceId, String currentTaskId) {
        var historicTasks = gateway.getHistoricTasksByProcessInstanceId(processInstanceId);
        for (var task : historicTasks) {
            if (!task.getTaskId().equals(currentTaskId)) {
                return task.getTaskDefinitionKey();
            }
        }
        return null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void urgeTask(String taskId, Long urgerId) {
        Task task = gateway.getTaskEntity(taskId);
        if (task == null) {
            throw new WorkflowException("任务不存在: " + taskId);
        }

        LambdaQueryWrapper<WfUrgeLog> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper
                .eq(WfUrgeLog::getTaskId, taskId)
                .eq(WfUrgeLog::getUrgeUserId, urgerId)
                .ge(WfUrgeLog::getUrgeTime, LocalDateTime.now().minusMinutes(5))
                .orderByDesc(WfUrgeLog::getUrgeTime)
                .last("LIMIT 1");
        WfUrgeLog lastUrge = urgeLogMapper.selectOne(queryWrapper);
        if (lastUrge != null) {
            throw new WorkflowException("催办过于频繁，请稍后再试");
        }

        WfUrgeLog urgeLog = new WfUrgeLog();
        urgeLog.setProcessInstanceId(task.getProcessInstanceId());
        urgeLog.setTaskId(taskId);
        urgeLog.setUrgeUserId(urgerId.toString());
        urgeLog.setTargetUserId(task.getAssignee());
        urgeLog.setUrgeTime(LocalDateTime.now());
        urgeLog.setChannel(WorkflowConstants.CHANNEL_SYSTEM);
        urgeLog.setDeleteFlag(WorkflowConstants.FLAG_NORMAL);
        urgeLog.setValidStatus(WorkflowConstants.FLAG_NORMAL);
        urgeLogMapper.insert(urgeLog);

        log.info("催办成功: taskId={}, urgerId={}", taskId, urgerId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addCc(String processInstanceId, List<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return;
        }

        for (Long userId : userIds) {
            WfCcRecord ccRecord = new WfCcRecord();
            ccRecord.setProcessInstanceId(processInstanceId);
            ccRecord.setCcUserId(userId.toString());
            ccRecord.setIsRead(WorkflowConstants.FLAG_UNREAD);
            ccRecord.setCreateTime(LocalDateTime.now());
            ccRecord.setDeleteFlag(WorkflowConstants.FLAG_NORMAL);
            ccRecord.setValidStatus(WorkflowConstants.FLAG_NORMAL);
            ccRecordMapper.insert(ccRecord);
        }

        log.info("添加抄送成功: processInstanceId={}, count={}", processInstanceId, userIds.size());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchApprove(List<String> taskIds, String comment, Long userId) {
        if (taskIds == null || taskIds.isEmpty()) {
            return;
        }

        for (String taskId : taskIds) {
            try {
                Task task = gateway.getTaskEntity(taskId);
                if (task != null) {
                    Map<String, Object> variables = new HashMap<>();
                    variables.put(
                            WorkflowConstants.VAR_RESULT,
                            ApprovalActionEnum.APPROVE.getCode().toLowerCase());
                    variables.put(WorkflowConstants.VAR_APPROVAL_COMMENT, comment);
                    variables.put(
                            WorkflowConstants.VAR_APPROVAL_ACTION,
                            ApprovalActionEnum.BATCH_APPROVE.getCode());
                    gateway.completeTask(taskId, variables);
                    log.info("批量审批通过: taskId={}", taskId);
                }
            } catch (Exception e) {
                log.error("批量审批失败: taskId={}", taskId, e);
            }
        }
    }
}
