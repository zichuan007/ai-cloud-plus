package com.ai.cloud.workflow.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.flowable.engine.HistoryService;
import org.flowable.engine.RepositoryService;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.engine.history.HistoricProcessInstance;
import org.flowable.task.api.Task;
import org.flowable.task.api.history.HistoricTaskInstance;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import com.ai.cloud.workflow.api.vo.ProcessInstanceVO;
import com.ai.cloud.workflow.api.vo.TaskQueryRequest;
import com.ai.cloud.workflow.api.vo.UserProcessStatsVO;
import com.ai.cloud.workflow.dao.entity.WfProcessApprovalRecords;
import com.ai.cloud.workflow.dao.mapper.WfProcessApprovalRecordsMapper;
import com.ai.cloud.workflow.service.WorkflowQueryService;
import com.ai.cloud.workflow.util.WorkflowDateConverter;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 工作流核心查询服务实现类 使用Flowable原生API查询流程实例、任务、审批历史等
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WorkflowQueryServiceImpl implements WorkflowQueryService {

    private final WfProcessApprovalRecordsMapper approvalRecordsMapper;
    private final RuntimeService runtimeService;
    private final TaskService taskService;
    private final HistoryService historyService;
    private final RepositoryService repositoryService;

    @Override
    public List<ProcessInstanceVO> queryProcessInstances(
            String processDefinitionKey,
            String status,
            Long initiatorId,
            LocalDateTime startTime,
            LocalDateTime endTime,
            String businessKey,
            Long tenantId) {
        log.debug(
                "查询流程实例: 流程定义={}, 状态={}, 发起人ID={}, 时间范围=[{},{}] 业务键={}, 租户ID={}",
                processDefinitionKey,
                status,
                initiatorId,
                startTime,
                endTime,
                businessKey,
                tenantId);

        List<ProcessInstanceVO> result = new java.util.ArrayList<>();

        // 1. 查询运行中的流程实例（从 ACT_RU_EXECUTION 表）
        org.flowable.engine.runtime.ProcessInstanceQuery runningQuery =
                runtimeService.createProcessInstanceQuery();
        if (processDefinitionKey != null && !processDefinitionKey.isEmpty()) {
            runningQuery.processDefinitionKey(processDefinitionKey);
        }
        if (initiatorId != null) {
            runningQuery.startedBy(initiatorId.toString());
        }
        if (businessKey != null && !businessKey.isEmpty()) {
            runningQuery.processInstanceBusinessKey(businessKey);
        }
        if (startTime != null) {
            runningQuery.startedAfter(WorkflowDateConverter.toDate(startTime));
        }
        if (endTime != null) {
            runningQuery.startedBefore(WorkflowDateConverter.toDate(endTime));
        }

        List<org.flowable.engine.runtime.ProcessInstance> runningInstances = runningQuery.list();
        for (org.flowable.engine.runtime.ProcessInstance instance : runningInstances) {
            ProcessInstanceVO vo = convertRunningToVO(instance);
            vo.setStatus("RUNNING");
            result.add(vo);
        }

        // 2. 查询已完成的流程实例（从 ACT_HI_PROCINST 表）
        org.flowable.engine.history.HistoricProcessInstanceQuery historicQuery =
                historyService.createHistoricProcessInstanceQuery();
        if (processDefinitionKey != null && !processDefinitionKey.isEmpty()) {
            historicQuery.processDefinitionKey(processDefinitionKey);
        }
        if (initiatorId != null) {
            historicQuery.startedBy(initiatorId.toString());
        }
        if (businessKey != null && !businessKey.isEmpty()) {
            historicQuery.processInstanceBusinessKey(businessKey);
        }
        if (startTime != null) {
            historicQuery.startedAfter(WorkflowDateConverter.toDate(startTime));
        }
        if (endTime != null) {
            historicQuery.startedBefore(WorkflowDateConverter.toDate(endTime));
        }

        // 3. 根据状态过滤：只查已完成、只查运行中、或全部
        if (status != null && !status.isEmpty()) {
            if ("COMPLETED".equals(status)) {
                historicQuery.finished();
            } else if ("RUNNING".equals(status)) {
                return result;
            }
        } else {
            historicQuery.finished();
        }

        List<HistoricProcessInstance> historicInstances = historicQuery.list();
        for (HistoricProcessInstance instance : historicInstances) {
            ProcessInstanceVO vo = convertHistoricToVO(instance);
            vo.setStatus(instance.getEndTime() != null ? "COMPLETED" : "RUNNING");
            result.add(vo);
        }

        return result;
    }

    @Override
    public List<WfProcessApprovalRecords> queryUserTasks(TaskQueryRequest request) {
        log.debug(
                "查询用户任务: 用户 ID={}, 状态={}, 租户 ID={}",
                request.getUserId(),
                request.getStatus(),
                request.getTenantId());

        // 1. 构建任务查询：支持 Assignee（已签收）和 Candidate（待签收）两种模式
        org.flowable.task.api.TaskQuery taskQuery = taskService.createTaskQuery();

        taskQuery
                .or()
                .taskAssignee(request.getUserId().toString())
                .taskCandidateUser(request.getUserId().toString())
                .endOr();

        if (request.getProcessDefinitionKey() != null
                && !request.getProcessDefinitionKey().isEmpty()) {
            taskQuery.processDefinitionKey(request.getProcessDefinitionKey());
        }

        // 2. 按创建时间倒序排列
        List<Task> tasks = taskQuery.orderByTaskCreateTime().desc().list();
        log.info("用户 {} 查询到 {} 个待办任务", request.getUserId(), tasks.size());

        // 3. 转换为审批记录实体（用于兼容现有逻辑）
        return tasks.stream()
                .map(
                        task -> {
                            WfProcessApprovalRecords record = new WfProcessApprovalRecords();
                            record.setTaskId(task.getId());
                            record.setProcessInstanceId(task.getProcessInstanceId());
                            record.setApproverId(request.getUserId());
                            record.setCurrentTaskStatus(task.getName());
                            record.setCreateTime(
                                    WorkflowDateConverter.toLocalDateTime(task.getCreateTime()));
                            return record;
                        })
                .collect(Collectors.toList());
    }

    @Override
    public List<WfProcessApprovalRecords> queryApprovalHistory(
            String processInstanceId, Long tenantId) {
        log.debug("查询审批历史: 流程实例ID={}, 租户ID={}", processInstanceId, tenantId);

        return approvalRecordsMapper.selectList(
                new LambdaQueryWrapper<WfProcessApprovalRecords>()
                        .eq(WfProcessApprovalRecords::getProcessInstanceId, processInstanceId)
                        .eq(WfProcessApprovalRecords::getTenantId, tenantId)
                        .orderByAsc(WfProcessApprovalRecords::getApprovalTime));
    }

    @Override
    public ProcessInstanceVO getCurrentTask(String processInstanceId) {
        log.debug("查询当前任务: 流程实例ID={}", processInstanceId);

        List<Task> tasks =
                taskService.createTaskQuery().processInstanceId(processInstanceId).list();

        if (!tasks.isEmpty()) {
            Task task = tasks.get(0);
            ProcessInstanceVO vo = new ProcessInstanceVO();
            vo.setProcessInstanceId(processInstanceId);
            vo.setCurrentTaskId(task.getId());
            vo.setCurrentTaskName(task.getName());
            vo.setCurrentAssigneeIds(task.getAssignee());
            return vo;
        }

        List<HistoricTaskInstance> historicTasks =
                historyService
                        .createHistoricTaskInstanceQuery()
                        .processInstanceId(processInstanceId)
                        .finished()
                        .orderByHistoricTaskInstanceEndTime()
                        .desc()
                        .list();

        if (!historicTasks.isEmpty()) {
            HistoricTaskInstance task = historicTasks.get(0);
            ProcessInstanceVO vo = new ProcessInstanceVO();
            vo.setProcessInstanceId(processInstanceId);
            vo.setCurrentTaskId(task.getId());
            vo.setCurrentTaskName(task.getName());
            return vo;
        }

        return null;
    }

    @Override
    public UserProcessStatsVO getProcessStatistics(Long tenantId, Long userId) {
        log.debug("获取流程统计: 租户ID={}, 用户ID={}", tenantId, userId);

        long pendingCount = taskService.createTaskQuery().taskAssignee(userId.toString()).count();

        long approvedCount =
                historyService
                        .createHistoricTaskInstanceQuery()
                        .taskAssignee(userId.toString())
                        .finished()
                        .count();

        long initiatedCount =
                historyService
                        .createHistoricProcessInstanceQuery()
                        .startedBy(userId.toString())
                        .count();

        long completedCount =
                historyService
                        .createHistoricProcessInstanceQuery()
                        .startedBy(userId.toString())
                        .finished()
                        .count();

        return UserProcessStatsVO.builder()
                .userId(userId)
                .monthYear(java.time.YearMonth.now().toString())
                .pendingApprovalCount(pendingCount)
                .approvedCount(approvedCount)
                .initiatedCount(initiatedCount)
                .completedCount(completedCount)
                .rejectedCount(0L)
                .avgProcessingTime(0)
                .efficiencyScore(java.math.BigDecimal.valueOf(0.0))
                .build();
    }

    /**
     * 查询指定用户的待办任务数量
     *
     * @param userId 用户ID
     * @param tenantId 租户ID
     * @return 待办任务数量
     */
    @Override
    public Long countPendingTasks(Long userId, Long tenantId) {
        log.debug("统计待办任务: 用户ID={}, 租户ID={}", userId, tenantId);

        return taskService.createTaskQuery().taskAssignee(userId.toString()).count();
    }

    /**
     * 查询指定用户的已办任务数量
     *
     * @param userId 用户ID
     * @param tenantId 租户ID
     * @return 已办任务数量
     */
    @Override
    public Long countCompletedTasks(Long userId, Long tenantId) {
        log.debug("统计已办任务: 用户ID={}, 租户ID={}", userId, tenantId);

        return historyService
                .createHistoricTaskInstanceQuery()
                .taskAssignee(userId.toString())
                .finished()
                .count();
    }

    /**
     * 查询流程定义信息
     *
     * @param processDefinitionKey 流程定义KEY
     * @param tenantId 租户ID
     * @return 流程定义信息
     */
    @Override
    public org.flowable.engine.repository.ProcessDefinition getProcessDefinition(
            String processDefinitionKey, Long tenantId) {
        log.debug("查询流程定义: 流程定义KEY={}, 租户ID={}", processDefinitionKey, tenantId);

        List<org.flowable.engine.repository.ProcessDefinition> definitions =
                repositoryService
                        .createProcessDefinitionQuery()
                        .processDefinitionKey(processDefinitionKey)
                        .latestVersion()
                        .list();

        if (!definitions.isEmpty()) {
            return definitions.get(0);
        }

        return null;
    }

    /**
     * 获取流程变量
     *
     * @param processInstanceId 流程实例ID
     * @return 流程变量映射
     */
    @Override
    public Map<String, Object> getProcessVariables(String processInstanceId) {
        log.debug("获取流程变量: 流程实例ID={}", processInstanceId);

        return runtimeService.getVariables(processInstanceId);
    }

    /**
     * 获取流程执行路径
     *
     * @param processInstanceId 流程实例ID
     * @return 执行路径信息
     */
    @Override
    public List<String> getProcessExecutionPath(String processInstanceId) {
        log.debug("获取流程执行路径: 流程实例ID={}", processInstanceId);

        // 查询历史活动实例来获取执行路径
        return historyService
                .createHistoricActivityInstanceQuery()
                .processInstanceId(processInstanceId)
                .orderByHistoricActivityInstanceStartTime()
                .asc()
                .list()
                .stream()
                .map(org.flowable.engine.history.HistoricActivityInstance::getActivityId)
                .distinct()
                .collect(Collectors.toList());
    }

    /**
     * 查询流程实例的活跃节点
     *
     * @param processInstanceId 流程实例ID
     * @return 活跃节点列表
     */
    @Override
    public List<String> getActiveNodes(String processInstanceId) {
        log.debug("查询活跃节点: 流程实例ID={}", processInstanceId);

        List<org.flowable.engine.runtime.Execution> executions =
                runtimeService
                        .createExecutionQuery()
                        .processInstanceId(processInstanceId)
                        .onlyChildExecutions()
                        .list();

        return executions.stream()
                .filter(execution -> execution.getActivityId() != null)
                .map(org.flowable.engine.runtime.Execution::getActivityId)
                .distinct()
                .collect(Collectors.toList());
    }

    /** 将运行中的流程实例转换为VO */
    private ProcessInstanceVO convertRunningToVO(
            org.flowable.engine.runtime.ProcessInstance entity) {
        ProcessInstanceVO vo =
                ProcessInstanceVO.builder()
                        .processInstanceId(entity.getId())
                        .processDefinitionKey(entity.getProcessDefinitionKey())
                        .businessKey(entity.getBusinessKey())
                        .startTime(WorkflowDateConverter.toLocalDateTime(entity.getStartTime()))
                        .build();

        org.flowable.engine.repository.ProcessDefinition processDefinition =
                repositoryService
                        .createProcessDefinitionQuery()
                        .processDefinitionId(entity.getProcessDefinitionId())
                        .singleResult();
        if (processDefinition != null) {
            vo.setProcessDefinitionName(processDefinition.getName());
        }

        Object initiatorId = runtimeService.getVariable(entity.getId(), "initiatorId");
        if (initiatorId != null) {
            try {
                vo.setInitiatorId(Long.parseLong(initiatorId.toString()));
            } catch (NumberFormatException e) {
                // 忽略格式错误
            }
        }
        Object initiatorName = runtimeService.getVariable(entity.getId(), "initiatorName");
        if (initiatorName != null) {
            vo.setInitiatorName(initiatorName.toString());
        }

        Object businessData = runtimeService.getVariable(entity.getId(), "businessData");
        if (businessData != null) {
            vo.setBusinessDataSummary(businessData.toString());
        }

        List<Task> tasks = taskService.createTaskQuery().processInstanceId(entity.getId()).list();
        if (!tasks.isEmpty()) {
            Task task = tasks.get(0);
            vo.setCurrentTaskId(task.getId());
            vo.setCurrentTaskName(task.getName());
            vo.setCurrentAssigneeIds(task.getAssignee());
        }

        return vo;
    }

    /** 将历史流程实例转换为VO */
    private ProcessInstanceVO convertHistoricToVO(HistoricProcessInstance entity) {
        ProcessInstanceVO vo =
                ProcessInstanceVO.builder()
                        .processInstanceId(entity.getId())
                        .processDefinitionKey(entity.getProcessDefinitionKey())
                        .businessKey(entity.getBusinessKey())
                        .startTime(WorkflowDateConverter.toLocalDateTime(entity.getStartTime()))
                        .endTime(WorkflowDateConverter.toLocalDateTime(entity.getEndTime()))
                        .build();

        org.flowable.engine.repository.ProcessDefinition processDefinition =
                repositoryService
                        .createProcessDefinitionQuery()
                        .processDefinitionId(entity.getProcessDefinitionId())
                        .singleResult();
        if (processDefinition != null) {
            vo.setProcessDefinitionName(processDefinition.getName());
        }

        if (entity.getStartUserId() != null) {
            try {
                vo.setInitiatorId(Long.parseLong(entity.getStartUserId()));
            } catch (NumberFormatException e) {
                // 忽略格式错误
            }
        }

        if (entity.getStartTime() != null && entity.getEndTime() != null) {
            long duration = entity.getEndTime().getTime() - entity.getStartTime().getTime();
            vo.setDurationSeconds((int) (duration / 1000));
        }

        return vo;
    }

    @Override
    public Object getTaskFormData(String taskId) {
        log.debug("获取任务表单数据: 任务ID={}", taskId);

        Task task = taskService.createTaskQuery().taskId(taskId).singleResult();
        HistoricTaskInstance historicTask = null;

        if (task == null) {
            historicTask =
                    historyService.createHistoricTaskInstanceQuery().taskId(taskId).singleResult();
            if (historicTask == null) {
                throw new RuntimeException("任务不存在: " + taskId);
            }
        }

        Map<String, Object> formData = new java.util.HashMap<>();
        formData.put("taskId", taskId);
        formData.put("taskName", task != null ? task.getName() : historicTask.getName());
        formData.put(
                "taskDefinitionKey",
                task != null ? task.getTaskDefinitionKey() : historicTask.getTaskDefinitionKey());
        formData.put(
                "processInstanceId",
                task != null ? task.getProcessInstanceId() : historicTask.getProcessInstanceId());

        return formData;
    }
}
