package com.ai.cloud.workflow.service.impl;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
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

import com.ai.cloud.workflow.api.vo.ProcessInstanceVO;
import com.ai.cloud.workflow.api.vo.TaskQueryRequest;
import com.ai.cloud.workflow.api.vo.UserProcessStatsVO;
import com.ai.cloud.workflow.dao.entity.WfProcessApprovalRecords;
import com.ai.cloud.workflow.dao.mapper.WfProcessApprovalRecordsMapper;
import com.ai.cloud.workflow.service.WorkflowQueryService;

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

    /**
     * 根据多种条件查询流程实例
     *
     * @param processDefinitionKey 流程定义KEY
     * @param status 流程状态
     * @param initiatorId 发起人ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param businessKey 业务键
     * @param tenantId 租户ID
     * @return 流程实例列表
     */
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

        // 合并查询运行中的和已完成的流程实例
        List<ProcessInstanceVO> result = new java.util.ArrayList<>();

        // 查询运行中的流程实例
        var runningQuery = runtimeService.createProcessInstanceQuery();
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
            runningQuery.startedAfter(convertToDate(startTime));
        }
        if (endTime != null) {
            runningQuery.startedBefore(convertToDate(endTime));
        }

        List<org.flowable.engine.runtime.ProcessInstance> runningInstances = runningQuery.list();
        for (var instance : runningInstances) {
            ProcessInstanceVO vo = convertRunningToVO(instance);
            vo.setStatus("RUNNING");
            result.add(vo);
        }

        // 查询已完成的流程实例
        var historicQuery = historyService.createHistoricProcessInstanceQuery();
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
            historicQuery.startedAfter(convertToDate(startTime));
        }
        if (endTime != null) {
            historicQuery.startedBefore(convertToDate(endTime));
        }

        // 根据状态过滤
        if (status != null && !status.isEmpty()) {
            if ("COMPLETED".equals(status)) {
                historicQuery.finished();
            } else if ("RUNNING".equals(status)) {
                // 运行中的已经在上面查询了
                return result;
            }
        } else {
            // 如果没有指定状态，查询已完成的
            historicQuery.finished();
        }

        List<HistoricProcessInstance> historicInstances = historicQuery.list();
        for (var instance : historicInstances) {
            ProcessInstanceVO vo = convertHistoricToVO(instance);
            vo.setStatus(instance.getEndTime() != null ? "COMPLETED" : "RUNNING");
            result.add(vo);
        }

        return result;
    }

    /**
     * 查询用户的任务
     *
     * @param request 任务查询请求
     * @return 任务列表
     */
    @Override
    public List<WfProcessApprovalRecords> queryUserTasks(TaskQueryRequest request) {
        log.debug(
                "查询用户任务: 用户 ID={}, 状态={}, 租户 ID={}",
                request.getUserId(),
                request.getStatus(),
                request.getTenantId());

        // 临时调试：查询所有任务
        var taskQuery = taskService.createTaskQuery();

        // 注释掉用户过滤，查看所有任务
        // taskQuery.or()
        //     .taskAssignee(request.getUserId().toString())
        //     .taskCandidateUser(request.getUserId().toString())
        //     .endOr();

        if (request.getProcessDefinitionKey() != null
                && !request.getProcessDefinitionKey().isEmpty()) {
            taskQuery.processDefinitionKey(request.getProcessDefinitionKey());
        }

        List<Task> tasks = taskQuery.orderByTaskCreateTime().desc().list();
        log.info("查询到 {} 个任务", tasks.size());
        for (Task t : tasks) {
            log.info("任务：{}, Assignee: {}", t.getName(), t.getAssignee());
        }

        // 转换为审批记录实体（用于兼容现有逻辑）
        return tasks.stream()
                .map(
                        task -> {
                            WfProcessApprovalRecords record = new WfProcessApprovalRecords();
                            record.setTaskId(task.getId());
                            record.setProcessInstanceId(task.getProcessInstanceId());
                            record.setApproverId(request.getUserId());
                            record.setCurrentTaskStatus(task.getName());
                            record.setCreateTime(convertToLocalDateTime(task.getCreateTime()));
                            return record;
                        })
                .collect(Collectors.toList());
    }

    /**
     * 查询流程实例的审批历史
     *
     * @param processInstanceId 流程实例 ID
     * @param tenantId 租户 ID
     * @return 审批记录列表
     */
    @Override
    public List<WfProcessApprovalRecords> queryApprovalHistory(
            String processInstanceId, Long tenantId) {
        log.debug("查询审批历史: 流程实例ID={}, 租户ID={}", processInstanceId, tenantId);

        // 从本地审批记录表查询
        return approvalRecordsMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<
                                WfProcessApprovalRecords>()
                        .eq(WfProcessApprovalRecords::getProcessInstanceId, processInstanceId)
                        .eq(WfProcessApprovalRecords::getTenantId, tenantId)
                        .orderByAsc(WfProcessApprovalRecords::getApprovalTime));
    }

    /**
     * 查询流程实例的当前任务
     *
     * @param processInstanceId 流程实例ID
     * @return 当前任务信息
     */
    @Override
    public ProcessInstanceVO getCurrentTask(String processInstanceId) {
        log.debug("查询当前任务: 流程实例ID={}", processInstanceId);

        // 查询运行中的任务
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

        // 如果没有运行中的任务，查询历史任务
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

    /**
     * 获取流程统计信息
     *
     * @param tenantId 租户ID
     * @param userId 用户ID
     * @return 流程统计信息
     */
    @Override
    public UserProcessStatsVO getProcessStatistics(Long tenantId, Long userId) {
        log.debug("获取流程统计: 租户ID={}, 用户ID={}", tenantId, userId);

        // 查询待办任务数量
        long pendingCount = taskService.createTaskQuery().taskAssignee(userId.toString()).count();

        // 查询已办任务数量（历史任务）
        long approvedCount =
                historyService
                        .createHistoricTaskInstanceQuery()
                        .taskAssignee(userId.toString())
                        .finished()
                        .count();

        // 查询发起的流程数量
        long initiatedCount =
                historyService
                        .createHistoricProcessInstanceQuery()
                        .startedBy(userId.toString())
                        .count();

        // 查询已完成的流程数量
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
                .rejectedCount(0L) // 需要从审批记录中统计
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
                        .startTime(convertToLocalDateTime(entity.getStartTime()))
                        .build();

        // 获取流程定义名称
        var processDefinition =
                repositoryService
                        .createProcessDefinitionQuery()
                        .processDefinitionId(entity.getProcessDefinitionId())
                        .singleResult();
        if (processDefinition != null) {
            vo.setProcessDefinitionName(processDefinition.getName());
        }

        // 获取发起人信息
        Object initiatorId = runtimeService.getVariable(entity.getId(), "initiatorId");
        if (initiatorId != null) {
            vo.setInitiatorId(Long.parseLong(initiatorId.toString()));
        }
        Object initiatorName = runtimeService.getVariable(entity.getId(), "initiatorName");
        if (initiatorName != null) {
            vo.setInitiatorName(initiatorName.toString());
        }

        // 获取业务数据摘要
        Object businessData = runtimeService.getVariable(entity.getId(), "businessData");
        if (businessData != null) {
            vo.setBusinessDataSummary(businessData.toString());
        }

        // 获取当前任务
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
                        .startTime(convertToLocalDateTime(entity.getStartTime()))
                        .endTime(convertToLocalDateTime(entity.getEndTime()))
                        .build();

        // 获取流程定义名称
        var processDefinition =
                repositoryService
                        .createProcessDefinitionQuery()
                        .processDefinitionId(entity.getProcessDefinitionId())
                        .singleResult();
        if (processDefinition != null) {
            vo.setProcessDefinitionName(processDefinition.getName());
        }

        // 设置发起人
        if (entity.getStartUserId() != null) {
            try {
                vo.setInitiatorId(Long.parseLong(entity.getStartUserId()));
            } catch (NumberFormatException e) {
                // 忽略
            }
        }

        // 计算耗时
        if (entity.getStartTime() != null && entity.getEndTime() != null) {
            long duration = entity.getEndTime().getTime() - entity.getStartTime().getTime();
            vo.setDurationSeconds((int) (duration / 1000));
        }

        return vo;
    }

    /** 将Date转换为LocalDateTime */
    private LocalDateTime convertToLocalDateTime(java.util.Date date) {
        if (date == null) {
            return null;
        }
        return Instant.ofEpochMilli(date.getTime())
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime();
    }

    /** 将LocalDateTime转换为Date */
    private java.util.Date convertToDate(LocalDateTime localDateTime) {
        if (localDateTime == null) {
            return null;
        }
        return java.util.Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
    }

    /**
     * 获取任务表单数据 获取指定任务的表单数据（如果流程定义了表单）
     *
     * @param taskId 任务ID
     * @return 表单数据
     */
    @Override
    public Object getTaskFormData(String taskId) {
        log.debug("获取任务表单数据: 任务ID={}", taskId);

        // 查询任务是否存在
        Task task = taskService.createTaskQuery().taskId(taskId).singleResult();
        HistoricTaskInstance historicTask = null;

        if (task == null) {
            // 可能是历史任务
            historicTask =
                    historyService.createHistoricTaskInstanceQuery().taskId(taskId).singleResult();
            if (historicTask == null) {
                throw new RuntimeException("任务不存在: " + taskId);
            }
        }

        // 获取表单属性（如果流程定义了表单）
        // Flowable 支持多种方式定义表单，这里返回基本的任务信息作为表单数据
        Map<String, Object> formData = new java.util.HashMap<>();
        formData.put("taskId", taskId);
        formData.put("taskName", task != null ? task.getName() : historicTask.getName());
        formData.put(
                "taskDefinitionKey",
                task != null ? task.getTaskDefinitionKey() : historicTask.getTaskDefinitionKey());
        formData.put(
                "processInstanceId",
                task != null ? task.getProcessInstanceId() : historicTask.getProcessInstanceId());

        // 如果有表单属性，可以进一步获取
        // List<FormProperty> formProperties = formService.getTaskFormData(taskId);

        return formData;
    }
}
