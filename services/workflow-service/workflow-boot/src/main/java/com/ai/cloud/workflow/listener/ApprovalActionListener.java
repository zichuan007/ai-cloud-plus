package com.ai.cloud.workflow.listener;

import java.time.LocalDateTime;

import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.ai.cloud.workflow.api.dto.ApprovalActionContext;
import com.ai.cloud.workflow.common.enums.ApprovalActionEnum;
import com.ai.cloud.workflow.event.ProcessRecalledEvent;
import com.ai.cloud.workflow.event.ProcessStartedEvent;
import com.ai.cloud.workflow.event.TaskApprovedEvent;
import com.ai.cloud.workflow.event.TaskDelegatedEvent;
import com.ai.cloud.workflow.event.TaskRejectedEvent;
import com.ai.cloud.workflow.event.TaskRetrievedEvent;
import com.ai.cloud.workflow.event.TaskSignedEvent;
import com.ai.cloud.workflow.event.TaskTransferredEvent;
import com.ai.cloud.workflow.service.ApprovalRecordService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 审批动作监听器 职责：监听所有审批相关事件，统一记录审批日志
 *
 * @author libin
 * @version V2.1.0
 * @since 2026-05-03
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ApprovalActionListener {

    private final ApprovalRecordService approvalRecordService;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onProcessStarted(ProcessStartedEvent event) {
        ApprovalActionContext context =
                ApprovalActionContext.builder()
                        .processInstanceId(event.getProcessInstanceId())
                        .approverId(event.getInitiatorId())
                        .approverName(event.getInitiatorName())
                        .approvalAction(ApprovalActionEnum.INITIATE.getCode())
                        .approvalComment("流程启动")
                        .approvalTime(LocalDateTime.now())
                        .tenantId(event.getTenantId())
                        .build();
        approvalRecordService.recordApprovalAction(context);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onTaskApproved(TaskApprovedEvent event) {
        ApprovalActionContext context =
                ApprovalActionContext.builder()
                        .processInstanceId(event.getProcessInstanceId())
                        .taskId(event.getTaskId())
                        .nodeId(event.getNodeDefKey())
                        .nodeName(event.getNodeName())
                        .approverId(event.getApproverId())
                        .approverName(event.getApproverName())
                        .approvalAction(ApprovalActionEnum.APPROVE.getCode())
                        .approvalComment(event.getComment())
                        .approvalTime(LocalDateTime.now())
                        .tenantId(event.getTenantId())
                        .build();
        approvalRecordService.recordApprovalAction(context);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onTaskRejected(TaskRejectedEvent event) {
        ApprovalActionContext context =
                ApprovalActionContext.builder()
                        .processInstanceId(event.getProcessInstanceId())
                        .taskId(event.getTaskId())
                        .nodeId(event.getNodeDefKey())
                        .nodeName(event.getNodeName())
                        .approverId(event.getApproverId())
                        .approverName(event.getApproverName())
                        .approvalAction(ApprovalActionEnum.REJECT.getCode())
                        .approvalComment(event.getComment())
                        .approvalTime(LocalDateTime.now())
                        .tenantId(event.getTenantId())
                        .build();
        approvalRecordService.recordApprovalAction(context);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onTaskRetrieved(TaskRetrievedEvent event) {
        ApprovalActionContext context =
                ApprovalActionContext.builder()
                        .processInstanceId(event.getProcessInstanceId())
                        .taskId(event.getTaskId())
                        .nodeId(event.getNodeDefKey())
                        .nodeName(event.getNodeName())
                        .approverId(event.getApproverId())
                        .approvalAction(ApprovalActionEnum.RETRIEVE.getCode())
                        .approvalComment("拿回任务")
                        .approvalTime(LocalDateTime.now())
                        .build();
        approvalRecordService.recordApprovalAction(context);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onTaskDelegated(TaskDelegatedEvent event) {
        ApprovalActionContext context =
                ApprovalActionContext.builder()
                        .processInstanceId(event.getProcessInstanceId())
                        .taskId(event.getTaskId())
                        .nodeId(event.getNodeDefKey())
                        .nodeName(event.getNodeName())
                        .approverId(event.getApproverId())
                        .approvalAction(ApprovalActionEnum.DELEGATE.getCode())
                        .approvalComment("委派给用户: " + event.getTargetUserId())
                        .approvalTime(LocalDateTime.now())
                        .build();
        approvalRecordService.recordApprovalAction(context);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onTaskTransferred(TaskTransferredEvent event) {
        ApprovalActionContext context =
                ApprovalActionContext.builder()
                        .processInstanceId(event.getProcessInstanceId())
                        .taskId(event.getTaskId())
                        .nodeId(event.getNodeDefKey())
                        .nodeName(event.getNodeName())
                        .approverId(event.getApproverId())
                        .approvalAction(ApprovalActionEnum.TRANSFER.getCode())
                        .approvalComment("转办给用户: " + event.getTargetUserId())
                        .approvalTime(LocalDateTime.now())
                        .build();
        approvalRecordService.recordApprovalAction(context);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onTaskSigned(TaskSignedEvent event) {
        ApprovalActionContext context =
                ApprovalActionContext.builder()
                        .processInstanceId(event.getProcessInstanceId())
                        .taskId(event.getTaskId())
                        .nodeId(event.getNodeDefKey())
                        .nodeName(event.getNodeName())
                        .approverId(event.getApproverId())
                        .approvalAction(ApprovalActionEnum.ADD_SIGN.getCode())
                        .approvalComment("加签用户: " + event.getTargetUserIds())
                        .approvalTime(LocalDateTime.now())
                        .build();
        approvalRecordService.recordApprovalAction(context);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onProcessRecalled(ProcessRecalledEvent event) {
        ApprovalActionContext context =
                ApprovalActionContext.builder()
                        .processInstanceId(event.getProcessInstanceId())
                        .approverId(event.getInitiatorId())
                        .approvalAction(ApprovalActionEnum.RECALL.getCode())
                        .approvalComment("流程撤回: " + event.getReason())
                        .approvalTime(LocalDateTime.now())
                        .build();
        approvalRecordService.recordApprovalAction(context);
    }
}
