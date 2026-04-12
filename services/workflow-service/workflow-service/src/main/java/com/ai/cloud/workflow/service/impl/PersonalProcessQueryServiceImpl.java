package com.ai.cloud.workflow.service.impl;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.flowable.engine.HistoryService;
import org.flowable.engine.RepositoryService;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.engine.runtime.ProcessInstance;
import org.flowable.task.api.Task;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.ai.cloud.common.core.response.EnhancedResult;
import com.ai.cloud.workflow.api.dto.ProcessInstanceUpdateContext;
import com.ai.cloud.workflow.api.vo.ApprovalLogVO;
import com.ai.cloud.workflow.api.vo.ApprovalQueryRequest;
import com.ai.cloud.workflow.api.vo.ApprovedCountRequest;
import com.ai.cloud.workflow.api.vo.ApprovedQueryRequest;
import com.ai.cloud.workflow.api.vo.ApprovedRecordVO;
import com.ai.cloud.workflow.api.vo.InitiateProcessRequest;
import com.ai.cloud.workflow.api.vo.PendingApprovalVO;
import com.ai.cloud.workflow.api.vo.ProcessInstanceDetailVO;
import com.ai.cloud.workflow.api.vo.ProcessInstanceVO;
import com.ai.cloud.workflow.api.vo.ProcessQueryRequest;
import com.ai.cloud.workflow.api.vo.UserProcessStatsVO;
import com.ai.cloud.workflow.dao.entity.WfProcessApprovalRecords;
import com.ai.cloud.workflow.dao.entity.WfProcessInstancesView;
import com.ai.cloud.workflow.dao.mapper.WfProcessApprovalRecordsMapper;
import com.ai.cloud.workflow.dao.mapper.WfProcessInstancesViewMapper;
import com.ai.cloud.workflow.service.PersonalProcessQueryService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 工作流个人流程查询服务实现类 使用Flowable原生API查询个人流程数据
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PersonalProcessQueryServiceImpl implements PersonalProcessQueryService {

    private final WfProcessApprovalRecordsMapper approvalRecordsMapper;
    private final WfProcessInstancesViewMapper processInstanceViewMapper;
    private final RuntimeService runtimeService;
    private final TaskService taskService;
    private final HistoryService historyService;
    private final RepositoryService repositoryService;

    @Override
    public EnhancedResult<List<ProcessInstanceVO>> queryInitiatedProcesses(
            Long userId, ProcessQueryRequest request) {

        log.debug("查询我发起的流程: 用户ID={}, 租户ID={}", userId, request.getTenantId());

        // 使用Flowable HistoryService查询已完成的流程
        org.flowable.engine.history.HistoricProcessInstanceQuery historicQuery =
                historyService.createHistoricProcessInstanceQuery();
        historicQuery.startedBy(userId.toString());

        // 添加查询条件
        if (request.getStatus() != null && !request.getStatus().isEmpty()) {
            if ("COMPLETED".equals(request.getStatus())) {
                historicQuery.finished();
            } else if ("RUNNING".equals(request.getStatus())) {
                // 查询运行中的
                List<ProcessInstanceVO> runningResults = queryRunningProcesses(userId, request);
                return EnhancedResult.successPage(
                        runningResults,
                        runningResults.size(),
                        (int) request.getPageSize(),
                        (int) request.getPageNum());
            }
        } else {
            historicQuery.finished();
        }

        if (request.getStartTime() != null) {
            historicQuery.startedAfter(convertToDate(request.getStartTime()));
        }

        if (request.getEndTime() != null) {
            historicQuery.startedBefore(convertToDate(request.getEndTime()));
        }

        if (request.getProcessDefinitionKey() != null
                && !request.getProcessDefinitionKey().isEmpty()) {
            historicQuery.processDefinitionKey(request.getProcessDefinitionKey());
        }

        // 分页查询 - Flowable 6.8.0 不支持排序方法,直接查询
        int offset = (int) ((request.getPageNum() - 1) * request.getPageSize());
        List<org.flowable.engine.history.HistoricProcessInstance> historicInstances =
                historicQuery.listPage(offset, (int) request.getPageSize());

        long total = historicQuery.count();

        // 转换为VO
        List<ProcessInstanceVO> processInstanceVOs =
                historicInstances.stream()
                        .map(this::convertHistoricToVO)
                        .collect(Collectors.toList());

        // 同时查询运行中的流程
        List<ProcessInstanceVO> runningResults = queryRunningProcesses(userId, request);
        List<ProcessInstanceVO> allResults = new ArrayList<>(runningResults);
        allResults.addAll(processInstanceVOs);

        return EnhancedResult.successPage(
                allResults,
                total + runningResults.size(),
                (int) request.getPageSize(),
                (int) request.getPageNum());
    }

    private List<ProcessInstanceVO> queryRunningProcesses(
            Long userId, ProcessQueryRequest request) {

        org.flowable.engine.runtime.ProcessInstanceQuery runningQuery =
                runtimeService.createProcessInstanceQuery();
        runningQuery.startedBy(userId.toString());

        if (request.getStatus() != null && "RUNNING".equals(request.getStatus())) {
            // 只查询运行中的
        } else if (request.getStatus() != null && !request.getStatus().isEmpty()) {
            return new ArrayList<>();
        }

        if (request.getProcessDefinitionKey() != null
                && !request.getProcessDefinitionKey().isEmpty()) {
            runningQuery.processDefinitionKey(request.getProcessDefinitionKey());
        }

        // Flowable 6.8.0 不支持排序方法,直接查询
        List<ProcessInstance> runningInstances = runningQuery.list();
        return runningInstances.stream().map(this::convertRunningToVO).collect(Collectors.toList());
    }

    @Override
    public EnhancedResult<List<PendingApprovalVO>> queryPendingApprovals(
            Long userId, ApprovalQueryRequest request) {

        log.debug("查询待审批: 用户ID={}, 租户ID={}", userId, request.getTenantId());

        // 使用Flowable TaskService查询待办任务
        org.flowable.task.api.TaskQuery taskQuery = taskService.createTaskQuery();
        taskQuery.taskAssignee(userId.toString());

        if (request.getProcessDefinitionKey() != null
                && !request.getProcessDefinitionKey().isEmpty()) {
            taskQuery.processDefinitionKey(request.getProcessDefinitionKey());
        }

        // 分页查询
        int offset = (int) ((request.getPageNum() - 1) * request.getPageSize());
        List<Task> tasks =
                taskQuery
                        .orderByTaskCreateTime()
                        .desc()
                        .listPage(offset, (int) request.getPageSize());

        long total = taskQuery.count();

        // 转换为VO
        List<PendingApprovalVO> pendingApprovals =
                tasks.stream()
                        .map(this::convertTaskToPendingApprovalVO)
                        .collect(Collectors.toList());

        return EnhancedResult.successPage(
                pendingApprovals, total, (int) request.getPageSize(), (int) request.getPageNum());
    }

    @Override
    public EnhancedResult<List<ApprovedRecordVO>> queryApprovedRecords(
            Long userId, ApprovedQueryRequest request) {

        log.debug("查询已审批记录: 用户ID={}, 租户ID={}", userId, request.getTenantId());

        // 从本地审批记录表查询已审批记录
        LambdaQueryWrapper<WfProcessApprovalRecords> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WfProcessApprovalRecords::getApproverId, userId)
                .in(
                        WfProcessApprovalRecords::getApprovalAction,
                        "APPROVE",
                        "REJECT",
                        "REDIRECT",
                        "DELEGATE")
                .eq(WfProcessApprovalRecords::getTenantId, request.getTenantId())
                .orderByDesc(WfProcessApprovalRecords::getApprovalTime);

        // 添加时间范围筛选
        if (request.getStartTime() != null && request.getEndTime() != null) {
            wrapper.between(
                    WfProcessApprovalRecords::getApprovalTime,
                    request.getStartTime(),
                    request.getEndTime());
        }

        // 添加流程定义类型筛选
        if (request.getProcessDefinitionKey() != null
                && !request.getProcessDefinitionKey().isEmpty()) {
            wrapper.eq(
                    WfProcessApprovalRecords::getProcessDefinitionKey,
                    request.getProcessDefinitionKey());
        }

        // 添加审批动作筛选
        if (request.getApprovalAction() != null && !request.getApprovalAction().isEmpty()) {
            wrapper.eq(WfProcessApprovalRecords::getApprovalAction, request.getApprovalAction());
        }

        // 分页查询
        Page<WfProcessApprovalRecords> page =
                new Page<>(request.getPageNum(), request.getPageSize());
        Page<WfProcessApprovalRecords> resultPage = approvalRecordsMapper.selectPage(page, wrapper);

        // 转换为VO
        List<ApprovedRecordVO> approvedRecords =
                resultPage.getRecords().stream()
                        .map(this::convertToApprovedRecordVO)
                        .collect(Collectors.toList());

        return EnhancedResult.successPage(
                approvedRecords,
                resultPage.getTotal(),
                (int) resultPage.getSize(),
                (int) resultPage.getCurrent());
    }

    @Override
    public Long countPendingApprovals(Long userId, Long tenantId) {

        log.debug("统计待审批数量: 用户ID={}, 租户ID={}", userId, tenantId);

        return taskService.createTaskQuery().taskAssignee(userId.toString()).count();
    }

    @Override
    public Long countApprovedRecords(Long userId, ApprovedCountRequest request) {

        log.debug("统计已审批数量: 用户ID={}, 租户ID={}", userId, request.getTenantId());

        LambdaQueryWrapper<WfProcessApprovalRecords> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WfProcessApprovalRecords::getApproverId, userId)
                .in(
                        WfProcessApprovalRecords::getApprovalAction,
                        "APPROVE",
                        "REJECT",
                        "REDIRECT",
                        "DELEGATE")
                .eq(WfProcessApprovalRecords::getTenantId, request.getTenantId());

        if (request.getStartTime() != null && request.getEndTime() != null) {
            wrapper.between(
                    WfProcessApprovalRecords::getApprovalTime,
                    request.getStartTime(),
                    request.getEndTime());
        }

        return approvalRecordsMapper.selectCount(wrapper).longValue();
    }

    @Override
    public List<ApprovalLogVO> getApprovalLogs(String processInstanceId, Long tenantId) {

        log.debug("查询审批日志: 流程实例ID={}, 租户ID={}", processInstanceId, tenantId);

        // 从本地审批记录表查询
        LambdaQueryWrapper<WfProcessApprovalRecords> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WfProcessApprovalRecords::getProcessInstanceId, processInstanceId)
                .eq(WfProcessApprovalRecords::getTenantId, tenantId)
                .orderByAsc(WfProcessApprovalRecords::getApprovalTime);

        List<WfProcessApprovalRecords> records = approvalRecordsMapper.selectList(wrapper);

        return records.stream().map(this::convertToApprovalLogVO).collect(Collectors.toList());
    }

    @Override
    public UserProcessStatsVO getUserProcessStats(Long userId, String monthYear, Long tenantId) {

        log.debug("获取用户流程统计: 用户ID={}, 月份={}, 租户ID={}", userId, monthYear, tenantId);

        // 使用Flowable API统计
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
                .monthYear(monthYear)
                .pendingApprovalCount(pendingCount)
                .approvedCount(approvedCount)
                .initiatedCount(initiatedCount)
                .completedCount(completedCount)
                .rejectedCount(0L)
                .avgProcessingTime(0)
                .efficiencyScore(java.math.BigDecimal.ZERO)
                .build();
    }

    @Override
    public ProcessInstanceDetailVO getProcessInstanceDetail(
            String processInstanceId, Long userId, Long tenantId) {

        log.debug("获取流程实例详情: 流程实例ID={}, 用户ID={}, 租户ID={}", processInstanceId, userId, tenantId);

        // 查询运行中的流程实例
        ProcessInstance runningInstance =
                runtimeService
                        .createProcessInstanceQuery()
                        .processInstanceId(processInstanceId)
                        .singleResult();

        ProcessInstanceVO processInstanceVO;
        if (runningInstance != null) {
            processInstanceVO = convertRunningToVO(runningInstance);
            processInstanceVO.setStatus("RUNNING");
        } else {
            // 查询历史流程实例
            org.flowable.engine.history.HistoricProcessInstance historicInstance =
                    historyService
                            .createHistoricProcessInstanceQuery()
                            .processInstanceId(processInstanceId)
                            .singleResult();

            if (historicInstance == null) {
                throw new RuntimeException("流程实例不存在");
            }
            processInstanceVO = convertHistoricToVO(historicInstance);
            processInstanceVO.setStatus("COMPLETED");
        }

        // 验证权限（发起人或当前审批人）
        if (processInstanceVO.getInitiatorId() != null
                && !processInstanceVO.getInitiatorId().equals(userId)) {
            // 检查用户是否为当前审批人
            List<Task> tasks =
                    taskService
                            .createTaskQuery()
                            .processInstanceId(processInstanceId)
                            .taskAssignee(userId.toString())
                            .list();

            if (tasks.isEmpty()) {
                throw new RuntimeException("无权查看此流程实例");
            }
        }

        // 查询审批日志
        List<ApprovalLogVO> approvalLogs = getApprovalLogs(processInstanceId, tenantId);

        // 构建详情对象
        return ProcessInstanceDetailVO.builder()
                .processInstance(processInstanceVO)
                .approvalLogs(approvalLogs)
                .build();
    }

    @Override
    public void createProcessInstanceView(
            String processInstanceId, InitiateProcessRequest request) {
        // 创建流程实例视图记录（保留此方法用于兼容）
        try {
            WfProcessInstancesView view = new WfProcessInstancesView();
            view.setProcessInstanceId(processInstanceId);
            view.setProcessDefinitionKey(request.getProcessDefinitionKey());
            view.setInitiatorId(request.getInitiatorId());
            view.setInitiatorName(request.getInitiatorName());
            view.setBusinessKey(request.getBusinessKey());

            // 设置业务数据摘要
            if (request.getBusinessData() != null) {
                view.setBusinessDataSummary(request.getBusinessData().toString());
            }

            view.setStatus("RUNNING");
            view.setStartTime(LocalDateTime.now());
            view.setPriority(request.getPriority());
            view.setTenantId(request.getTenantId());
            view.setCreateUserId(
                    request.getInitiatorId() != null ? request.getInitiatorId().toString() : null);

            processInstanceViewMapper.insert(view);
        } catch (Exception e) {
            log.warn("创建流程实例视图记录失败 (可能表不存在): {}", e.getMessage());
        }
    }

    @Override
    public void updateProcessInstanceView(
            String processInstanceId, ProcessInstanceUpdateContext context) {
        // 更新流程实例视图记录
        try {
            LambdaQueryWrapper<WfProcessInstancesView> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(WfProcessInstancesView::getProcessInstanceId, processInstanceId);

            WfProcessInstancesView updateView = new WfProcessInstancesView();
            if (context.getCurrentTaskId() != null) {
                updateView.setCurrentTaskId(context.getCurrentTaskId());
            }
            if (context.getCurrentTaskName() != null) {
                updateView.setCurrentTaskName(context.getCurrentTaskName());
            }
            if (context.getCurrentAssigneeIds() != null) {
                updateView.setCurrentAssigneeIds(context.getCurrentAssigneeIds());
            }
            if (context.getCurrentAssigneeNames() != null) {
                updateView.setCurrentAssigneeNames(context.getCurrentAssigneeNames());
            }
            if (context.getStatus() != null) {
                updateView.setStatus(context.getStatus());
            }
            if (context.getProgressPercentage() != null) {
                updateView.setProgressPercentage(context.getProgressPercentage());
            }

            processInstanceViewMapper.update(updateView, wrapper);
        } catch (Exception e) {
            log.warn("更新流程实例视图记录失败 (可能表不存在): {}", e.getMessage());
        }
    }

    // 转换方法
    private ProcessInstanceVO convertRunningToVO(ProcessInstance entity) {

        ProcessInstanceVO vo =
                ProcessInstanceVO.builder()
                        .processInstanceId(entity.getId())
                        .processDefinitionKey(entity.getProcessDefinitionKey())
                        .businessKey(entity.getBusinessKey())
                        .startTime(convertToLocalDateTime(entity.getStartTime()))
                        .status("RUNNING")
                        .build();

        // 获取发起人信息
        Object initiatorId = runtimeService.getVariable(entity.getId(), "initiatorId");
        if (initiatorId != null) {
            try {
                vo.setInitiatorId(Long.parseLong(initiatorId.toString()));
            } catch (NumberFormatException e) {
                // 忽略
            }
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

    private ProcessInstanceVO convertHistoricToVO(
            org.flowable.engine.history.HistoricProcessInstance entity) {

        ProcessInstanceVO vo =
                ProcessInstanceVO.builder()
                        .processInstanceId(entity.getId())
                        .processDefinitionKey(entity.getProcessDefinitionKey())
                        .businessKey(entity.getBusinessKey())
                        .startTime(convertToLocalDateTime(entity.getStartTime()))
                        .endTime(convertToLocalDateTime(entity.getEndTime()))
                        .build();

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

    private PendingApprovalVO convertTaskToPendingApprovalVO(Task task) {

        String priority = "MEDIUM";
        int p = task.getPriority();
        if (p >= 80) {
            priority = "HIGH";
        } else if (p >= 50) {
            priority = "MEDIUM";
        } else {
            priority = "LOW";
        }

        // 获取processDefinitionKey
        String processDefKey = "";
        try {
            org.flowable.engine.repository.ProcessDefinition pd =
                    repositoryService.getProcessDefinition(task.getProcessDefinitionId());
            if (pd != null) {
                processDefKey = pd.getKey();
            }
        } catch (Exception e) {
            log.warn("获取流程定义失败: {}", e.getMessage());
        }

        return PendingApprovalVO.builder()
                .taskId(task.getId())
                .processInstanceId(task.getProcessInstanceId())
                .processDefinitionKey(processDefKey)
                .processDefinitionName(task.getName())
                .nodeName(task.getName())
                .createTime(convertToLocalDateTime(task.getCreateTime()))
                .dueTime(convertToLocalDateTime(task.getDueDate()))
                .priority(priority)
                .build();
    }

    private ApprovedRecordVO convertToApprovedRecordVO(WfProcessApprovalRecords record) {

        return ApprovedRecordVO.builder()
                .taskId(record.getTaskId())
                .processInstanceId(record.getProcessInstanceId())
                .processDefinitionKey(record.getProcessDefinitionKey())
                .processDefinitionName(record.getProcessDefinitionName())
                .nodeName(record.getNodeName())
                .initiatorName(record.getInitiatorName())
                .approvalAction(record.getApprovalAction())
                .approvalComment(record.getApprovalComment())
                .approvalTime(record.getApprovalTime())
                .durationSeconds(record.getDurationSeconds())
                .build();
    }

    private ApprovalLogVO convertToApprovalLogVO(WfProcessApprovalRecords record) {

        return ApprovalLogVO.builder()
                .taskId(record.getTaskId())
                .nodeName(record.getNodeName())
                .approverId(record.getApproverId())
                .approverName(record.getApproverName())
                .approvalAction(record.getApprovalAction())
                .approvalComment(record.getApprovalComment())
                .approvalTime(record.getApprovalTime())
                .durationSeconds(record.getDurationSeconds())
                .build();
    }

    private String getPriorityText(Integer priority) {

        if (priority == null) {
            return "MEDIUM";
        }
        if (priority >= 80) {
            return "HIGH";
        }
        if (priority >= 50) {
            return "MEDIUM";
        }
        return "LOW";
    }

    private LocalDateTime convertToLocalDateTime(java.util.Date date) {

        if (date == null) {
            return null;
        }
        return Instant.ofEpochMilli(date.getTime())
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime();
    }

    private java.util.Date convertToDate(LocalDateTime localDateTime) {

        if (localDateTime == null) {
            return null;
        }
        return java.util.Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
    }
}
