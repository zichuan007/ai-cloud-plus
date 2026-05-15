package com.ai.cloud.workflow.gateway.impl;

import java.io.InputStream;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.flowable.bpmn.model.BpmnModel;
import org.flowable.engine.HistoryService;
import org.flowable.engine.ProcessEngine;
import org.flowable.engine.ProcessEngineConfiguration;
import org.flowable.engine.RepositoryService;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.engine.history.HistoricActivityInstance;
import org.flowable.engine.repository.ProcessDefinition;
import org.flowable.engine.runtime.ChangeActivityStateBuilder;
import org.flowable.engine.runtime.Execution;
import org.flowable.engine.runtime.ProcessInstance;
import org.flowable.identitylink.api.IdentityLink;
import org.flowable.image.ProcessDiagramGenerator;
import org.flowable.task.api.Task;
import org.flowable.task.api.history.HistoricTaskInstance;
import org.springframework.stereotype.Component;

import com.ai.cloud.workflow.gateway.ProcessEngineGateway;
import com.ai.cloud.workflow.gateway.dto.HistoricTaskDetail;
import com.ai.cloud.workflow.gateway.dto.ProcessDefinitionDetail;
import com.ai.cloud.workflow.gateway.dto.ProcessInstanceDetail;
import com.ai.cloud.workflow.gateway.dto.TaskDetail;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Flowable 流程引擎网关实现 封装所有 Flowable 原生服务调用，对外提供统一的业务接口
 *
 * @author libin
 * @version V1.0
 * @since 2026-05-02
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class FlowableProcessEngineGateway implements ProcessEngineGateway {

    private final TaskService taskService;
    private final RuntimeService runtimeService;
    private final RepositoryService repositoryService;
    private final HistoryService historyService;
    private final ProcessEngine processEngine;

    // ==================== 流程实例操作 ====================

    @Override
    public String startProcess(
            String processDefKey, String businessKey, Map<String, Object> variables) {
        log.info("启动流程: processDefKey={}, businessKey={}", processDefKey, businessKey);
        ProcessInstance instance =
                runtimeService.startProcessInstanceByKey(processDefKey, businessKey, variables);
        log.info("流程启动成功: processInstanceId={}", instance.getId());
        return instance.getId();
    }

    @Override
    public void deleteProcessInstance(String processInstanceId, String reason) {
        log.info("删除流程实例: processInstanceId={}, reason={}", processInstanceId, reason);
        runtimeService.deleteProcessInstance(processInstanceId, reason);
    }

    @Override
    public void suspendProcessInstance(String processInstanceId) {
        log.info("挂起流程实例: processInstanceId={}", processInstanceId);
        runtimeService.suspendProcessInstanceById(processInstanceId);
    }

    @Override
    public void activateProcessInstance(String processInstanceId) {
        log.info("激活流程实例: processInstanceId={}", processInstanceId);
        runtimeService.activateProcessInstanceById(processInstanceId);
    }

    @Override
    public ProcessInstanceDetail getProcessInstance(String processInstanceId) {
        ProcessInstance running = getRunningProcessInstance(processInstanceId);
        if (running != null) {
            return convertToProcessInstanceDetail(running);
        }

        org.flowable.engine.history.HistoricProcessInstance historic =
                getHistoricProcessInstance(processInstanceId);
        if (historic != null) {
            return convertToProcessInstanceDetail(historic);
        }

        return null;
    }

    @Override
    public ProcessInstance getRunningProcessInstance(String processInstanceId) {
        return runtimeService
                .createProcessInstanceQuery()
                .processInstanceId(processInstanceId)
                .singleResult();
    }

    @Override
    public org.flowable.engine.history.HistoricProcessInstance getHistoricProcessInstance(
            String processInstanceId) {
        return historyService
                .createHistoricProcessInstanceQuery()
                .processInstanceId(processInstanceId)
                .singleResult();
    }

    // ==================== 任务操作 ====================

    @Override
    public TaskDetail getTask(String taskId) {
        Task task = getTaskEntity(taskId);
        return task != null ? convertToTaskDetail(task) : null;
    }

    @Override
    public Task getTaskEntity(String taskId) {
        return taskService.createTaskQuery().taskId(taskId).singleResult();
    }

    @Override
    public void completeTask(String taskId, Map<String, Object> variables) {
        log.info("完成任务: taskId={}", taskId);
        taskService.complete(taskId, variables);
    }

    @Override
    public void claimTask(String taskId, String userId) {
        log.info("签收任务: taskId={}, userId={}", taskId, userId);
        taskService.claim(taskId, userId);
    }

    @Override
    public void setAssignee(String taskId, String userId) {
        log.info("设置办理人: taskId={}, userId={}", taskId, userId);
        taskService.setAssignee(taskId, userId);
    }

    @Override
    public void delegateTask(String taskId, String userId) {
        log.info("委派任务: taskId={}, userId={}", taskId, userId);
        taskService.delegateTask(taskId, userId);
    }

    @Override
    public void addCandidateUser(String taskId, String userId) {
        log.info("添加候选用户: taskId={}, userId={}", taskId, userId);
        taskService.addUserIdentityLink(
                taskId, userId, org.flowable.identitylink.api.IdentityLinkType.CANDIDATE);
    }

    @Override
    public List<TaskDetail> getActiveTasksByProcessInstanceId(String processInstanceId) {
        return getActiveTaskEntities(processInstanceId).stream()
                .map(this::convertToTaskDetail)
                .collect(Collectors.toList());
    }

    @Override
    public List<Task> getActiveTaskEntities(String processInstanceId) {
        return taskService.createTaskQuery().processInstanceId(processInstanceId).list();
    }

    @Override
    public boolean isTaskCandidateUser(String taskId, String userId) {
        return taskService.createTaskQuery().taskId(taskId).taskCandidateUser(userId).count() > 0;
    }

    @Override
    public List<IdentityLink> getIdentityLinksForTask(String taskId) {
        return taskService.getIdentityLinksForTask(taskId);
    }

    // ==================== 流程变量 ====================

    @Override
    public void setProcessVariables(String processInstanceId, Map<String, Object> variables) {
        runtimeService.setVariables(processInstanceId, variables);
    }

    @Override
    public void setProcessVariable(String processInstanceId, String variableName, Object value) {
        runtimeService.setVariable(processInstanceId, variableName, value);
    }

    @Override
    public Object getProcessVariable(String processInstanceId, String variableName) {
        return runtimeService.getVariable(processInstanceId, variableName);
    }

    @Override
    public Map<String, Object> getProcessVariables(String processInstanceId) {
        return runtimeService.getVariables(processInstanceId);
    }

    @Override
    public void removeProcessVariable(String processInstanceId, String variableName) {
        runtimeService.removeVariable(processInstanceId, variableName);
    }

    // ==================== 流程跳转 ====================

    @Override
    public ChangeActivityStateBuilder createChangeActivityStateBuilder(String processInstanceId) {
        return runtimeService
                .createChangeActivityStateBuilder()
                .processInstanceId(processInstanceId);
    }

    // ==================== 历史查询 ====================

    @Override
    public List<HistoricTaskDetail> getHistoricTasksByProcessInstanceId(String processInstanceId) {
        return getHistoricTaskEntities(processInstanceId).stream()
                .map(this::convertToHistoricTaskDetail)
                .collect(Collectors.toList());
    }

    @Override
    public List<HistoricTaskInstance> getHistoricTaskEntities(String processInstanceId) {
        return historyService
                .createHistoricTaskInstanceQuery()
                .processInstanceId(processInstanceId)
                .orderByHistoricTaskInstanceEndTime()
                .desc()
                .list();
    }

    // ==================== BPMN 模型 ====================

    @Override
    public BpmnModel getBpmnModel(String processDefinitionId) {
        return repositoryService.getBpmnModel(processDefinitionId);
    }

    // ==================== 评论 ====================

    @Override
    public void addComment(String taskId, String processInstanceId, String comment) {
        taskService.addComment(taskId, processInstanceId, comment);
    }

    // ==================== 多实例 ====================

    @Override
    public void addMultiInstanceExecution(
            String activityId, String executionId, Map<String, Object> variables) {
        log.info("添加多实例分支: activityId={}, executionId={}", activityId, executionId);
        runtimeService.addMultiInstanceExecution(activityId, executionId, variables);
    }

    // ==================== 流程定义 ====================

    @Override
    public ProcessDefinition getLatestProcessDefinition(String processDefKey) {
        List<ProcessDefinition> definitions =
                repositoryService
                        .createProcessDefinitionQuery()
                        .processDefinitionKey(processDefKey)
                        .latestVersion()
                        .list();
        return definitions.isEmpty() ? null : definitions.get(0);
    }

    @Override
    public List<ProcessDefinition> getProcessDefinitions(String processDefKey) {
        return repositoryService
                .createProcessDefinitionQuery()
                .processDefinitionKey(processDefKey)
                .list();
    }

    @Override
    public List<ProcessDefinitionDetail> getAllLatestProcessDefinitions() {
        List<ProcessDefinition> definitions =
                repositoryService
                        .createProcessDefinitionQuery()
                        .latestVersion()
                        .orderByProcessDefinitionName()
                        .asc()
                        .list();

        return definitions.stream()
                .map(this::convertToProcessDefinitionDetail)
                .collect(Collectors.toList());
    }

    // ==================== 流程图 ====================

    @Override
    public InputStream generateProcessInstanceDiagram(String processInstanceId) {
        String processDefinitionId;

        ProcessInstance instance = getRunningProcessInstance(processInstanceId);
        if (instance != null) {
            processDefinitionId = instance.getProcessDefinitionId();
        } else {
            org.flowable.engine.history.HistoricProcessInstance history =
                    getHistoricProcessInstance(processInstanceId);
            if (history == null) {
                throw new RuntimeException("流程实例不存在：" + processInstanceId);
            }
            processDefinitionId = history.getProcessDefinitionId();
        }

        BpmnModel bpmnModel = repositoryService.getBpmnModel(processDefinitionId);
        if (bpmnModel == null || bpmnModel.getLocationMap().isEmpty()) {
            log.warn("该流程定义没有图形信息 (XML 中缺少 BPMNDiagram 坐标信息)");
            return null;
        }

        List<String> currentActivityIds = new ArrayList<>();
        if (instance != null) {
            currentActivityIds = runtimeService.getActiveActivityIds(processInstanceId);
        }

        List<String> executedActivityIds =
                historyService
                        .createHistoricActivityInstanceQuery()
                        .processInstanceId(processInstanceId)
                        .finished()
                        .list()
                        .stream()
                        .map(HistoricActivityInstance::getActivityId)
                        .distinct()
                        .collect(Collectors.toList());

        ProcessEngineConfiguration config = processEngine.getProcessEngineConfiguration();
        ProcessDiagramGenerator diagramGenerator = config.getProcessDiagramGenerator();

        return diagramGenerator.generateDiagram(
                bpmnModel,
                "png",
                currentActivityIds,
                executedActivityIds,
                "宋体",
                "宋体",
                "宋体",
                null,
                1.0,
                true);
    }

    // ==================== 执行流查询 ====================

    @Override
    public List<Execution> getExecutions(String processInstanceId) {
        return runtimeService.createExecutionQuery().processInstanceId(processInstanceId).list();
    }

    // ==================== 类型转换 ====================

    private ProcessInstanceDetail convertToProcessInstanceDetail(ProcessInstance entity) {
        return ProcessInstanceDetail.builder()
                .processInstanceId(entity.getId())
                .processDefinitionKey(entity.getProcessDefinitionKey())
                .processDefinitionId(entity.getProcessDefinitionId())
                .businessKey(entity.getBusinessKey())
                .startUserId(entity.getStartUserId())
                .startTime(
                        entity.getStartTime() != null
                                ? entity.getStartTime()
                                        .toInstant()
                                        .atZone(ZoneId.systemDefault())
                                        .toLocalDateTime()
                                : null)
                .status("RUNNING")
                .suspended(entity.isSuspended())
                .tenantId(entity.getTenantId())
                .build();
    }

    private ProcessInstanceDetail convertToProcessInstanceDetail(
            org.flowable.engine.history.HistoricProcessInstance entity) {
        return ProcessInstanceDetail.builder()
                .processInstanceId(entity.getId())
                .processDefinitionKey(entity.getProcessDefinitionKey())
                .processDefinitionId(entity.getProcessDefinitionId())
                .businessKey(entity.getBusinessKey())
                .startUserId(entity.getStartUserId())
                .startTime(
                        entity.getStartTime() != null
                                ? entity.getStartTime()
                                        .toInstant()
                                        .atZone(ZoneId.systemDefault())
                                        .toLocalDateTime()
                                : null)
                .endTime(
                        entity.getEndTime() != null
                                ? entity.getEndTime()
                                        .toInstant()
                                        .atZone(ZoneId.systemDefault())
                                        .toLocalDateTime()
                                : null)
                .status(entity.getEndTime() != null ? "COMPLETED" : "RUNNING")
                .suspended(false)
                .tenantId(entity.getTenantId())
                .build();
    }

    private TaskDetail convertToTaskDetail(Task entity) {
        // Task 没有 processDefinitionKey，需要通过流程实例查询
        String processDefKey = null;
        ProcessInstance pi = getRunningProcessInstance(entity.getProcessInstanceId());
        if (pi != null) {
            processDefKey = pi.getProcessDefinitionKey();
        } else {
            org.flowable.engine.history.HistoricProcessInstance hi =
                    getHistoricProcessInstance(entity.getProcessInstanceId());
            if (hi != null) {
                processDefKey = hi.getProcessDefinitionKey();
            }
        }

        return TaskDetail.builder()
                .taskId(entity.getId())
                .taskDefinitionKey(entity.getTaskDefinitionKey())
                .taskName(entity.getName())
                .description(entity.getDescription())
                .assignee(entity.getAssignee())
                .processInstanceId(entity.getProcessInstanceId())
                .processDefinitionKey(processDefKey)
                .executionId(entity.getExecutionId())
                .createTime(
                        entity.getCreateTime() != null
                                ? entity.getCreateTime()
                                        .toInstant()
                                        .atZone(ZoneId.systemDefault())
                                        .toLocalDateTime()
                                : null)
                .dueDate(
                        entity.getDueDate() != null
                                ? entity.getDueDate()
                                        .toInstant()
                                        .atZone(ZoneId.systemDefault())
                                        .toLocalDateTime()
                                : null)
                .priority(entity.getPriority())
                .parentTaskId(entity.getParentTaskId())
                .tenantId(entity.getTenantId())
                .build();
    }

    private ProcessDefinitionDetail convertToProcessDefinitionDetail(ProcessDefinition entity) {
        return ProcessDefinitionDetail.builder()
                .id(entity.getId())
                .key(entity.getKey())
                .name(entity.getName())
                .version(entity.getVersion())
                .category(entity.getCategory())
                .suspended(entity.isSuspended())
                .deploymentId(entity.getDeploymentId())
                .build();
    }

    private HistoricTaskDetail convertToHistoricTaskDetail(HistoricTaskInstance entity) {
        // HistoricTaskInstance 没有 processDefinitionKey，需要通过历史流程实例查询
        String processDefKey = null;
        org.flowable.engine.history.HistoricProcessInstance hi =
                getHistoricProcessInstance(entity.getProcessInstanceId());
        if (hi != null) {
            processDefKey = hi.getProcessDefinitionKey();
        }

        return HistoricTaskDetail.builder()
                .taskId(entity.getId())
                .taskDefinitionKey(entity.getTaskDefinitionKey())
                .taskName(entity.getName())
                .description(entity.getDescription())
                .assignee(entity.getAssignee())
                .processInstanceId(entity.getProcessInstanceId())
                .processDefinitionKey(processDefKey)
                .executionId(entity.getExecutionId())
                .createTime(
                        entity.getCreateTime() != null
                                ? entity.getCreateTime()
                                        .toInstant()
                                        .atZone(ZoneId.systemDefault())
                                        .toLocalDateTime()
                                : null)
                .endTime(
                        entity.getEndTime() != null
                                ? entity.getEndTime()
                                        .toInstant()
                                        .atZone(ZoneId.systemDefault())
                                        .toLocalDateTime()
                                : null)
                .durationInMillis(entity.getDurationInMillis())
                .deleteReason(entity.getDeleteReason())
                .tenantId(entity.getTenantId())
                .build();
    }
}
