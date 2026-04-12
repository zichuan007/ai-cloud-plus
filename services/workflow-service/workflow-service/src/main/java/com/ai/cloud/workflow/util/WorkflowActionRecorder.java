package com.ai.cloud.workflow.util;

import java.time.LocalDateTime;
import java.util.Map;

import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.task.api.Task;

import com.ai.cloud.workflow.api.dto.ApprovalActionContext;
import com.ai.cloud.workflow.api.vo.ApproveTaskRequest;
import com.ai.cloud.workflow.api.vo.InitiateProcessRequest;
import com.ai.cloud.workflow.api.vo.RejectTaskRequest;
import com.ai.cloud.workflow.api.vo.RollbackProcessRequest;
import com.ai.cloud.workflow.api.vo.TerminateProcessRequest;
import com.ai.cloud.workflow.service.ApprovalRecordService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 工作流操作日志记录器 统一封装各类审批操作的日志记录逻辑，消除多个 Service 中重复的 Builder 代码
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-12
 */
@Slf4j
@RequiredArgsConstructor
public class WorkflowActionRecorder {

    private final ApprovalRecordService approvalRecordService;
    private final TaskService taskService;
    private final RuntimeService runtimeService;

    /**
     * 记录流程启动日志
     *
     * @param processInstanceId 流程实例ID
     * @param request 启动请求
     */
    public void recordProcessInitiation(String processInstanceId, InitiateProcessRequest request) {
        ApprovalActionContext context =
                ApprovalActionContext.builder()
                        .processInstanceId(processInstanceId)
                        .taskId(null)
                        .nodeId(null)
                        .nodeName("流程启动")
                        .initiatorId(request.getInitiatorId())
                        .initiatorName(request.getInitiatorName())
                        .approverId(request.getInitiatorId())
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
     * @param action 审批动作 (APPROVE/COSIGNATURE)
     */
    public void recordTaskApproval(ApproveTaskRequest request, String action) {
        Task task = taskService.createTaskQuery().taskId(request.getTaskId()).singleResult();
        if (task == null) {
            return;
        }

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

    /**
     * 记录任务拒绝操作
     *
     * @param request 拒绝请求
     */
    public void recordTaskRejection(RejectTaskRequest request) {
        Task task = taskService.createTaskQuery().taskId(request.getTaskId()).singleResult();
        if (task == null) {
            return;
        }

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

    /**
     * 记录会签操作
     *
     * @param request 会签请求
     * @param currentCount 当前会签数
     * @param requiredCount 所需会签数
     */
    public void recordCosignatureAction(
            ApproveTaskRequest request, int currentCount, int requiredCount) {
        Task task = taskService.createTaskQuery().taskId(request.getTaskId()).singleResult();
        if (task == null) {
            return;
        }

        boolean isComplete = currentCount >= requiredCount;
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
                                        + currentCount
                                        + "/"
                                        + requiredCount
                                        + ")")
                        .approvalTime(LocalDateTime.now())
                        .previousTaskStatus("COSIGNATURE_IN_PROGRESS")
                        .currentTaskStatus(isComplete ? "COMPLETED" : "COSIGNATURE_IN_PROGRESS")
                        .tenantId(request.getTenantId())
                        .businessDataSnapshot(
                                request.getBusinessData() != null
                                        ? request.getBusinessData().toString()
                                        : null)
                        .build();

        approvalRecordService.recordApprovalAction(context);
    }

    /**
     * 记录回退操作
     *
     * @param request 回退请求
     */
    public void recordRollbackAction(RollbackProcessRequest request) {
        ApprovalActionContext context =
                ApprovalActionContext.builder()
                        .processInstanceId(request.getProcessInstanceId())
                        .taskId(null)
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
    public void recordTerminationAction(TerminateProcessRequest request) {
        ApprovalActionContext context =
                ApprovalActionContext.builder()
                        .processInstanceId(request.getProcessInstanceId())
                        .taskId(null)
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
     * 构建通用流程变量（用于启动流程）
     *
     * @param request 启动请求
     * @return 流程变量映射
     */
    public static Map<String, Object> buildCommonVariables(InitiateProcessRequest request) {
        Map<String, Object> variables = new java.util.HashMap<>();
        variables.put("initiatorId", request.getInitiatorId());
        variables.put("initiatorName", request.getInitiatorName());
        variables.put("businessKey", request.getBusinessKey());
        variables.put("priority", request.getPriority());
        variables.put("businessData", request.getBusinessData());
        return variables;
    }

    /** 设置回退流程变量 */
    public void setRollbackVariables(RollbackProcessRequest request) {
        String instanceId = request.getProcessInstanceId();
        runtimeService.setVariable(instanceId, "rollback_to", request.getTargetNodeId());
        runtimeService.setVariable(instanceId, "rollback_reason", request.getReason());
        runtimeService.setVariable(instanceId, "rollback_by", request.getOperatorId());
        runtimeService.setVariable(instanceId, "rollback_time", LocalDateTime.now());
        log.info("流程回退标记完成: 流程实例ID={}", instanceId);
    }
}
