package com.ai.cloud.workflow.service.impl;

import java.time.LocalDateTime;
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

import com.ai.cloud.workflow.api.dto.ApprovalActionContext;
import com.ai.cloud.workflow.api.dto.ProcessInstanceUpdateContext;
import com.ai.cloud.workflow.api.vo.ApproveTaskRequest;
import com.ai.cloud.workflow.api.vo.InitiateProcessRequest;
import com.ai.cloud.workflow.api.vo.RejectTaskRequest;
import com.ai.cloud.workflow.api.vo.RollbackProcessRequest;
import com.ai.cloud.workflow.api.vo.TerminateProcessRequest;
import com.ai.cloud.workflow.dao.entity.WfProcessInstancesView;
import com.ai.cloud.workflow.dao.mapper.WfProcessInstancesViewMapper;
import com.ai.cloud.workflow.service.ApprovalRecordService;
import com.ai.cloud.workflow.service.PersonalProcessQueryService;
import com.ai.cloud.workflow.service.WorkflowCoreService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 工作流核心服务实现类 实现流程启动、审批、回退、终止等核心操作
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WorkflowCoreServiceImpl implements WorkflowCoreService {

    private final RuntimeService runtimeService;
    private final TaskService taskService;
    private final HistoryService historyService;
    private final WfProcessInstancesViewMapper processInstanceViewMapper;
    private final ApprovalRecordService approvalRecordService;
    private final PersonalProcessQueryService personalProcessQueryService;

    /**
     * 启动流程实例 根据流程定义KEY启动一个新的流程实例，并设置初始变量
     *
     * @param request 启动流程请求对象
     * @return 流程实例ID
     */
    @Override
    @Transactional
    public String initiateProcess(InitiateProcessRequest request) {

        try {
            log.info(
                    "开始启动流程: 流程定义KEY={}, 发起人ID={}",
                    request.getProcessDefinitionKey(),
                    request.getInitiatorId());

            // 准备流程变量
            Map<String, Object> variables = new HashMap<>();
            variables.put("initiatorId", request.getInitiatorId());
            variables.put("initiatorName", request.getInitiatorName());
            variables.put("businessKey", request.getBusinessKey());
            variables.put("priority", request.getPriority());
            variables.put("businessData", request.getBusinessData());

            // 如果提供了额外的变量，则合并
            if (request.getVariables() != null) {
                variables.putAll(request.getVariables());
            }

            // 启动流程实例
            ProcessInstance processInstance =
                    runtimeService
                            .createProcessInstanceBuilder()
                            .processDefinitionKey(request.getProcessDefinitionKey())
                            .businessKey(request.getBusinessKey())
                            .variables(variables)
                            .start();

            String processInstanceId = processInstance.getId();
            log.info("流程启动成功: 流程实例ID={}", processInstanceId);

            // 创建流程实例视图记录
            createProcessInstanceView(processInstanceId, request);

            // 记录流程启动日志
            recordProcessInitiation(processInstanceId, request);

            return processInstanceId;
        } catch (Exception e) {
            log.error(
                    "启动流程失败: 流程定义KEY={}, 错误信息={}",
                    request.getProcessDefinitionKey(),
                    e.getMessage(),
                    e);
            throw new RuntimeException("启动流程失败: " + e.getMessage(), e);
        }
    }

    /**
     * 审批任务 - 同意 处理用户对任务的同意操作，完成任务并推进流程
     *
     * @param request 审批任务请求对象
     */
    @Override
    @Transactional
    public void approveTask(ApproveTaskRequest request) {

        try {
            log.info("开始审批任务: 任务ID={}, 审批人ID={}", request.getTaskId(), request.getApproverId());

            // 查询任务（不限制 Assignee，支持候选任务）
            Task task = taskService.createTaskQuery().taskId(request.getTaskId()).singleResult();

            if (task == null) {
                throw new RuntimeException("任务不存在: " + request.getTaskId());
            }

            // 如果是候选任务，先 claim
            if (task.getAssignee() == null) {
                taskService.claim(request.getTaskId(), request.getApproverId().toString());
                log.info("已认领任务: 任务ID={}, 认领人ID={}", request.getTaskId(), request.getApproverId());
            }

            // 准备任务变量
            Map<String, Object> variables = new HashMap<>();
            variables.put("result", "pass"); // 表示通过
            variables.put("approvalComment", request.getComment());
            variables.put("approvalAction", "APPROVE");

            // 完成任务
            taskService.complete(request.getTaskId(), variables);

            log.info("任务审批完成: 任务ID={}", request.getTaskId());

            // 记录审批操作
            recordTaskApproval(request, "APPROVE");

        } catch (Exception e) {
            log.error("审批任务失败: 任务ID={}, 错误信息={}", request.getTaskId(), e.getMessage(), e);
            throw new RuntimeException("审批任务失败: " + e.getMessage(), e);
        }
    }

    /**
     * 审批任务 - 拒绝 处理用户对任务的拒绝操作，可能终止流程或退回上一节点
     *
     * @param request 拒绝任务请求对象
     */
    @Override
    @Transactional
    public void rejectTask(RejectTaskRequest request) {

        try {
            log.info("开始拒绝任务: 任务ID={}, 拒绝人ID={}", request.getTaskId(), request.getApproverId());

            // 查询任务（不限制 Assignee，支持候选任务）
            Task task = taskService.createTaskQuery().taskId(request.getTaskId()).singleResult();

            if (task == null) {
                throw new RuntimeException("任务不存在: " + request.getTaskId());
            }

            // 如果是候选任务，先 claim
            if (task.getAssignee() == null) {
                taskService.claim(request.getTaskId(), request.getApproverId().toString());
            }

            // 准备任务变量
            Map<String, Object> variables = new HashMap<>();
            variables.put("result", "reject"); // 表示拒绝
            variables.put("approvalComment", request.getComment());
            variables.put("approvalAction", "REJECT");

            // 完成任务
            taskService.complete(request.getTaskId(), variables);

            log.info("任务拒绝完成: 任务ID={}", request.getTaskId());

            // 记录审批操作
            recordTaskRejection(request);

        } catch (Exception e) {
            log.error("拒绝任务失败: 任务ID={}, 错误信息={}", request.getTaskId(), e.getMessage(), e);
            throw new RuntimeException("拒绝任务失败: " + e.getMessage(), e);
        }
    }

    /**
     * 会签任务 处理多人同时审批同一任务的情况，需达到指定人数的同意才能通过
     *
     * @param request 会签任务请求对象
     */
    @Override
    @Transactional
    public void cosignTask(ApproveTaskRequest request) {

        try {
            log.info("开始会签任务: 任务ID={}, 审批人ID={}", request.getTaskId(), request.getApproverId());

            // 验证任务是否存在且属于当前用户
            Task task =
                    taskService
                            .createTaskQuery()
                            .taskId(request.getTaskId())
                            .taskCandidateUser(request.getApproverId().toString())
                            .singleResult();

            if (task == null) {
                throw new RuntimeException("任务不存在或当前用户不是候选人: " + request.getTaskId());
            }

            // 获取当前会签信息
            String cosignatureApprovals =
                    (String)
                            runtimeService.getVariable(
                                    task.getExecutionId(), "cosignature_approvals");
            if (cosignatureApprovals == null) {
                cosignatureApprovals = "";
            }

            // 添加当前审批人到会签列表
            cosignatureApprovals += request.getApproverId() + ",";
            runtimeService.setVariable(
                    task.getExecutionId(), "cosignature_approvals", cosignatureApprovals);

            // 更新会签计数
            Integer cosignatureCount =
                    (Integer)
                            runtimeService.getVariable(task.getExecutionId(), "cosignature_count");
            if (cosignatureCount == null) {
                cosignatureCount = 1;
            } else {
                cosignatureCount++;
            }
            runtimeService.setVariable(
                    task.getExecutionId(), "cosignature_count", cosignatureCount);

            // 检查是否达到会签要求
            Integer requiredSignatures =
                    (Integer)
                            runtimeService.getVariable(
                                    task.getExecutionId(), "required_signatures");
            if (requiredSignatures == null) {
                requiredSignatures = 1; // 默认需要1个人同意
            }

            log.info("会签进度: 当前{}/总共{}", cosignatureCount, requiredSignatures);

            // 如果达到会签要求，则完成任务
            if (cosignatureCount >= requiredSignatures) {
                Map<String, Object> variables = new HashMap<>();
                variables.put("result", "pass");
                variables.put("approvalComment", request.getComment());
                variables.put("approvalAction", "APPROVE");
                variables.put("cosignature_complete", true);

                taskService.complete(request.getTaskId(), variables);

                log.info("会签任务完成: 任务ID={}, 总共{}个审批人", request.getTaskId(), cosignatureCount);
            } else {
                log.info(
                        "会签任务待续: 任务ID={}, 还需要{}个审批人",
                        request.getTaskId(),
                        requiredSignatures - cosignatureCount);
            }

            // 记录会签操作
            recordCosignatureAction(request, cosignatureCount, requiredSignatures);

        } catch (Exception e) {
            log.error("会签任务失败: 任务ID={}, 错误信息={}", request.getTaskId(), e.getMessage(), e);
            throw new RuntimeException("会签任务失败: " + e.getMessage(), e);
        }
    }

    /**
     * 回退流程 将流程实例回退到指定节点，通常用于修正错误或重新审批
     *
     * @param request 回退流程请求对象
     */
    @Override
    @Transactional
    public void rollbackProcess(RollbackProcessRequest request) {

        try {
            log.info(
                    "开始回退流程: 流程实例ID={}, 目标节点={}",
                    request.getProcessInstanceId(),
                    request.getTargetNodeId());

            // 检查回退规则和权限
            if (!canRollback(request.getProcessInstanceId(), request.getTargetNodeId())) {
                throw new RuntimeException("无法回退到指定节点: " + request.getTargetNodeId());
            }

            // 这里可以根据具体需求实现不同的回退策略
            // 例如：撤销到某个历史节点、重置某些变量、重启部分流程等
            // 当前实现为简单标记流程进入回退状态
            runtimeService.setVariable(
                    request.getProcessInstanceId(), "rollback_to", request.getTargetNodeId());
            runtimeService.setVariable(
                    request.getProcessInstanceId(), "rollback_reason", request.getReason());
            runtimeService.setVariable(
                    request.getProcessInstanceId(), "rollback_by", request.getOperatorId());
            runtimeService.setVariable(
                    request.getProcessInstanceId(), "rollback_time", LocalDateTime.now());

            log.info("流程回退标记完成: 流程实例ID={}", request.getProcessInstanceId());

            // 更新流程实例视图状态
            ProcessInstanceUpdateContext updateContext =
                    ProcessInstanceUpdateContext.builder()
                            .status("ROLLED_BACK")
                            .currentTaskId(null) // 清空当前任务ID，因为流程已回退
                            .currentTaskName("回退至节点: " + request.getTargetNodeId())
                            .build();
            updateProcessInstanceView(request.getProcessInstanceId(), updateContext);

            // 记录回退操作
            recordRollbackAction(request);

        } catch (Exception e) {
            log.error(
                    "回退流程失败: 流程实例ID={}, 错误信息={}",
                    request.getProcessInstanceId(),
                    e.getMessage(),
                    e);
            throw new RuntimeException("回退流程失败: " + e.getMessage(), e);
        }
    }

    /**
     * 终止流程 强制终止流程实例，不再继续执行后续节点
     *
     * @param request 终止流程请求对象
     */
    @Override
    @Transactional
    public void terminateProcess(TerminateProcessRequest request) {

        try {
            log.info(
                    "开始终止流程: 流程实例ID={}, 终止原因={}",
                    request.getProcessInstanceId(),
                    request.getReason());

            // 删除流程实例
            runtimeService.deleteProcessInstance(
                    request.getProcessInstanceId(), request.getReason());

            log.info("流程终止完成: 流程实例ID={}", request.getProcessInstanceId());

            // 更新流程实例视图状态为已终止
            ProcessInstanceUpdateContext updateContext =
                    ProcessInstanceUpdateContext.builder()
                            .status("TERMINATED")
                            .endTime(LocalDateTime.now())
                            .build();
            updateProcessInstanceView(request.getProcessInstanceId(), updateContext);

            // 记录终止操作
            recordTerminationAction(request);

        } catch (Exception e) {
            log.error(
                    "终止流程失败: 流程实例ID={}, 错误信息={}",
                    request.getProcessInstanceId(),
                    e.getMessage(),
                    e);
            throw new RuntimeException("终止流程失败: " + e.getMessage(), e);
        }
    }

    /**
     * 获取流程实例详情 根据流程实例ID获取完整的流程实例信息
     *
     * @param processInstanceId 流程实例ID
     * @return 流程实例详情
     */
    @Override
    public WfProcessInstancesView getProcessInstanceDetail(String processInstanceId) {

        // 首先尝试从Flowable运行时服务查询
        org.flowable.engine.runtime.ProcessInstance runningInstance =
                runtimeService
                        .createProcessInstanceQuery()
                        .processInstanceId(processInstanceId)
                        .singleResult();

        if (runningInstance != null) {
            return convertRunningToView(runningInstance);
        }

        // 如果没有运行中的，从历史服务查询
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

    /** 将运行中的流程实例转换为视图实体 */
    private WfProcessInstancesView convertRunningToView(
            org.flowable.engine.runtime.ProcessInstance entity) {
        WfProcessInstancesView view = new WfProcessInstancesView();
        view.setProcessInstanceId(entity.getId());
        view.setProcessDefinitionKey(entity.getProcessDefinitionKey());
        view.setBusinessKey(entity.getBusinessKey());
        view.setStartTime(convertToLocalDateTime(entity.getStartTime()));
        view.setStatus("RUNNING");

        // 获取发起人信息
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

        // 获取当前任务信息
        List<Task> tasks = taskService.createTaskQuery().processInstanceId(entity.getId()).list();
        if (!tasks.isEmpty()) {
            Task task = tasks.get(0);
            view.setCurrentTaskId(task.getId());
            view.setCurrentTaskName(task.getName());
            view.setCurrentAssigneeIds(task.getAssignee());
        }

        return view;
    }

    /** 将历史流程实例转换为视图实体 */
    private WfProcessInstancesView convertHistoricToView(
            org.flowable.engine.history.HistoricProcessInstance entity) {
        WfProcessInstancesView view = new WfProcessInstancesView();
        view.setProcessInstanceId(entity.getId());
        view.setProcessDefinitionKey(entity.getProcessDefinitionKey());
        view.setBusinessKey(entity.getBusinessKey());
        view.setStartTime(convertToLocalDateTime(entity.getStartTime()));
        view.setEndTime(convertToLocalDateTime(entity.getEndTime()));
        view.setStatus(entity.getEndTime() != null ? "COMPLETED" : "RUNNING");

        // 设置发起人
        if (entity.getStartUserId() != null) {
            try {
                view.setInitiatorId(Long.parseLong(entity.getStartUserId()));
            } catch (NumberFormatException e) {
                // 忽略
            }
        }

        // 计算耗时
        if (entity.getStartTime() != null && entity.getEndTime() != null) {
            long duration = entity.getEndTime().getTime() - entity.getStartTime().getTime();
            view.setDurationSeconds((int) (duration / 1000));
        }

        return view;
    }

    private LocalDateTime convertToLocalDateTime(java.util.Date date) {
        if (date == null) {
            return null;
        }
        return java.time.Instant.ofEpochMilli(date.getTime())
                .atZone(java.time.ZoneId.systemDefault())
                .toLocalDateTime();
    }

    /**
     * 获取流程变量 获取指定流程实例的变量信息
     *
     * @param processInstanceId 流程实例ID
     * @return 流程变量映射
     */
    @Override
    public Map<String, Object> getProcessVariables(String processInstanceId) {

        return runtimeService.getVariables(processInstanceId);
    }

    /**
     * 设置流程变量 为指定流程实例设置变量
     *
     * @param processInstanceId 流程实例ID
     * @param variables 变量映射
     */
    @Override
    public void setProcessVariables(String processInstanceId, Map<String, Object> variables) {

        runtimeService.setVariables(processInstanceId, variables);
    }

    /**
     * 记录审批操作 在审批操作完成后记录审批日志
     *
     * @param context 审批操作上下文
     */
    @Override
    public void recordApprovalAction(ApprovalActionContext context) {

        approvalRecordService.recordApprovalAction(context);
    }

    /**
     * 更新流程实例视图 更新流程实例视图表中的相关信息
     *
     * @param processInstanceId 流程实例ID
     * @param context 更新上下文
     */
    @Override
    public void updateProcessInstanceView(
            String processInstanceId, ProcessInstanceUpdateContext context) {
        // 获取当前流程实例视图记录
        WfProcessInstancesView view = getProcessInstanceDetail(processInstanceId);
        if (view != null) {
            // 更新视图记录
            ProcessInstanceUpdateContext updateContext =
                    ProcessInstanceUpdateContext.builder()
                            .currentTaskId(context.getCurrentTaskId())
                            .currentTaskName(context.getCurrentTaskName())
                            .currentAssigneeIds(context.getCurrentAssigneeIds())
                            .currentAssigneeNames(context.getCurrentAssigneeNames())
                            .status(context.getStatus())
                            .progressPercentage(context.getProgressPercentage())
                            .build();

            personalProcessQueryService.updateProcessInstanceView(processInstanceId, updateContext);
        }
    }

    /**
     * 创建流程实例视图记录 在流程启动后创建对应的视图记录
     *
     * @param processInstanceId 流程实例ID
     * @param request 启动请求
     */
    private void createProcessInstanceView(
            String processInstanceId, InitiateProcessRequest request) {

        personalProcessQueryService.createProcessInstanceView(processInstanceId, request);
    }

    /**
     * 记录流程启动日志
     *
     * @param processInstanceId 流程实例ID
     * @param request 启动请求
     */
    private void recordProcessInitiation(String processInstanceId, InitiateProcessRequest request) {

        ApprovalActionContext context =
                ApprovalActionContext.builder()
                        .processInstanceId(processInstanceId)
                        .taskId(null) // 流程启动时尚无具体任务ID
                        .nodeId(null)
                        .nodeName("流程启动")
                        .initiatorId(request.getInitiatorId())
                        .initiatorName(request.getInitiatorName())
                        .approverId(request.getInitiatorId()) // 发起人即审批人
                        .approverName(request.getInitiatorName())
                        .approvalAction("INITIATE")
                        .approvalComment("流程启动")
                        .approvalTime(LocalDateTime.now())
                        .previousTaskStatus(null)
                        .currentTaskStatus("RUNNING")
                        .tenantId(request.getTenantId())
                        .businessDataSnapshot(
                                request.getBusinessData() != null
                                        ? request.getBusinessData().toString()
                                        : null)
                        .build();

        approvalRecordService.recordApprovalAction(context);
    }

    /**
     * 记录任务审批操作
     *
     * @param request 审批请求
     * @param action 审批动作
     */
    private void recordTaskApproval(ApproveTaskRequest request, String action) {
        // 获取任务信息
        Task task = taskService.createTaskQuery().taskId(request.getTaskId()).singleResult();

        if (task != null) {
            ApprovalActionContext context =
                    ApprovalActionContext.builder()
                            .processInstanceId(task.getProcessInstanceId())
                            .executionId(task.getExecutionId())
                            .taskId(request.getTaskId())
                            .nodeId(task.getTaskDefinitionKey())
                            .nodeName(task.getName())
                            .initiatorId(request.getInitiatorId())
                            .initiatorName(request.getInitiatorName())
                            .approverId(request.getApproverId())
                            .approverName(request.getApproverName())
                            .approvalAction(action)
                            .approvalComment(request.getComment())
                            .approvalTime(LocalDateTime.now())
                            .previousTaskStatus("ASSIGNED")
                            .currentTaskStatus("COMPLETED")
                            .tenantId(request.getTenantId())
                            .businessDataSnapshot(
                                    request.getBusinessData() != null
                                            ? request.getBusinessData().toString()
                                            : null)
                            .build();

            approvalRecordService.recordApprovalAction(context);
        }
    }

    /**
     * 记录任务拒绝操作
     *
     * @param request 拒绝请求
     */
    private void recordTaskRejection(RejectTaskRequest request) {
        // 获取任务信息
        Task task = taskService.createTaskQuery().taskId(request.getTaskId()).singleResult();

        if (task != null) {
            ApprovalActionContext context =
                    ApprovalActionContext.builder()
                            .processInstanceId(task.getProcessInstanceId())
                            .executionId(task.getExecutionId())
                            .taskId(request.getTaskId())
                            .nodeId(task.getTaskDefinitionKey())
                            .nodeName(task.getName())
                            .initiatorId(request.getInitiatorId())
                            .initiatorName(request.getInitiatorName())
                            .approverId(request.getApproverId())
                            .approverName(request.getApproverName())
                            .approvalAction("REJECT")
                            .approvalComment(request.getComment())
                            .approvalTime(LocalDateTime.now())
                            .previousTaskStatus("ASSIGNED")
                            .currentTaskStatus("REJECTED")
                            .tenantId(request.getTenantId())
                            .build();

            approvalRecordService.recordApprovalAction(context);
        }
    }

    /**
     * 记录会签操作
     *
     * @param request 会签请求
     * @param cosignatureCount 当前会签数
     * @param requiredSignatures 需要的会签数
     */
    private void recordCosignatureAction(
            ApproveTaskRequest request, Integer cosignatureCount, Integer requiredSignatures) {
        // 获取任务信息
        Task task = taskService.createTaskQuery().taskId(request.getTaskId()).singleResult();

        if (task != null) {
            ApprovalActionContext context =
                    ApprovalActionContext.builder()
                            .processInstanceId(task.getProcessInstanceId())
                            .executionId(task.getExecutionId())
                            .taskId(request.getTaskId())
                            .nodeId(task.getTaskDefinitionKey())
                            .nodeName(task.getName())
                            .initiatorId(request.getInitiatorId())
                            .initiatorName(request.getInitiatorName())
                            .approverId(request.getApproverId())
                            .approverName(request.getApproverName())
                            .approvalAction("COSIGNATURE")
                            .approvalComment(
                                    "会签操作 - "
                                            + request.getComment()
                                            + " (当前"
                                            + cosignatureCount
                                            + "/"
                                            + requiredSignatures
                                            + ")")
                            .approvalTime(LocalDateTime.now())
                            .previousTaskStatus("COSIGNATURE_IN_PROGRESS")
                            .currentTaskStatus(
                                    cosignatureCount >= requiredSignatures
                                            ? "COMPLETED"
                                            : "COSIGNATURE_IN_PROGRESS")
                            .tenantId(request.getTenantId())
                            .businessDataSnapshot(
                                    request.getBusinessData() != null
                                            ? request.getBusinessData().toString()
                                            : null)
                            .build();

            approvalRecordService.recordApprovalAction(context);
        }
    }

    /**
     * 记录回退操作
     *
     * @param request 回退请求
     */
    private void recordRollbackAction(RollbackProcessRequest request) {

        ApprovalActionContext context =
                ApprovalActionContext.builder()
                        .processInstanceId(request.getProcessInstanceId())
                        .taskId(null) // 回退时可能没有具体的任务ID
                        .nodeId(request.getTargetNodeId())
                        .nodeName("流程回退")
                        .initiatorId(request.getOperatorId())
                        .initiatorName(request.getOperatorName())
                        .approverId(request.getOperatorId())
                        .approverName(request.getOperatorName())
                        .approvalAction("ROLLBACK")
                        .approvalComment(
                                "回退到节点: "
                                        + request.getTargetNodeId()
                                        + ", 原因: "
                                        + request.getReason())
                        .approvalTime(LocalDateTime.now())
                        .previousTaskStatus("RUNNING")
                        .currentTaskStatus("ROLLED_BACK")
                        .tenantId(request.getTenantId())
                        .businessDataSnapshot(null)
                        .build();

        approvalRecordService.recordApprovalAction(context);
    }

    /**
     * 记录终止操作
     *
     * @param request 终止请求
     */
    private void recordTerminationAction(TerminateProcessRequest request) {

        ApprovalActionContext context =
                ApprovalActionContext.builder()
                        .processInstanceId(request.getProcessInstanceId())
                        .taskId(null) // 终止时可能没有具体的任务ID
                        .nodeId(null)
                        .nodeName("流程终止")
                        .initiatorId(request.getOperatorId())
                        .initiatorName(request.getOperatorName())
                        .approverId(request.getOperatorId())
                        .approverName(request.getOperatorName())
                        .approvalAction("TERMINATE")
                        .approvalComment("流程终止, 原因: " + request.getReason())
                        .approvalTime(LocalDateTime.now())
                        .previousTaskStatus("RUNNING")
                        .currentTaskStatus("TERMINATED")
                        .tenantId(request.getTenantId())
                        .businessDataSnapshot(null)
                        .build();

        approvalRecordService.recordApprovalAction(context);
    }

    /**
     * 检查是否可以回退到目标节点 实现回退规则校验逻辑
     *
     * @param processInstanceId 流程实例ID
     * @param targetNodeId 目标节点ID
     * @return 是否允许回退
     */
    private boolean canRollback(String processInstanceId, String targetNodeId) {
        // 这里可以实现复杂的回退规则检查
        // 如：检查是否为历史节点、是否有权限回退、是否已经完成等
        // 简单实现：假设都可以回退
        return true;
    }

    /**
     * 转办任务 将任务转办给其他用户处理
     *
     * @param taskId 任务ID
     * @param targetUserId 目标用户ID
     */
    @Override
    @Transactional
    public void transferTask(String taskId, Long targetUserId) {
        log.info("转办任务: 任务ID={}, 目标用户ID={}", taskId, targetUserId);

        // 查询任务是否存在
        Task task = taskService.createTaskQuery().taskId(taskId).singleResult();
        if (task == null) {
            throw new RuntimeException("任务不存在: " + taskId);
        }

        // 设置新的任务办理人
        taskService.setAssignee(taskId, targetUserId.toString());

        log.info("任务转办成功: 任务ID={}, 新办理人={}", taskId, targetUserId);
    }
}
