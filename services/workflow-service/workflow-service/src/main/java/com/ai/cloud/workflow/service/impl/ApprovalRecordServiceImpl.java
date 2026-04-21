package com.ai.cloud.workflow.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import com.ai.cloud.workflow.api.dto.ApprovalActionContext;
import com.ai.cloud.workflow.api.dto.ProcessInstanceUpdateContext;
import com.ai.cloud.workflow.dao.entity.WfProcessApprovalRecords;
import com.ai.cloud.workflow.dao.mapper.WfProcessApprovalRecordsMapper;
import com.ai.cloud.workflow.enums.ApprovalActionEnum;
import com.ai.cloud.workflow.service.ApprovalRecordService;
import com.ai.cloud.workflow.service.PersonalProcessQueryService;
import com.ai.cloud.workflow.service.WorkflowApprovalRecordService;

import lombok.RequiredArgsConstructor;

/**
 * 审批记录管理服务实现类 提供审批记录查询及流程状态更新等业务逻辑
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Service
@RequiredArgsConstructor
public class ApprovalRecordServiceImpl
        implements ApprovalRecordService, WorkflowApprovalRecordService {

    private final WfProcessApprovalRecordsMapper approvalRecordsMapper;
    private final PersonalProcessQueryService personalProcessQueryService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recordApprovalAction(ApprovalActionContext context) {

        WfProcessApprovalRecords record = new WfProcessApprovalRecords();
        record.setTraceId(java.util.UUID.randomUUID().toString());
        record.setProcessInstanceId(context.getProcessInstanceId());
        record.setExecutionId(context.getExecutionId());
        record.setTaskId(context.getTaskId());
        record.setNodeId(context.getNodeId());
        record.setNodeName(context.getNodeName());
        record.setInitiatorId(context.getInitiatorId());
        record.setInitiatorName(context.getInitiatorName());
        record.setApproverId(context.getApproverId());
        record.setApproverName(context.getApproverName());
        record.setApprovalAction(context.getApprovalAction());
        record.setApprovalComment(context.getApprovalComment());
        record.setAttachmentUrls(context.getAttachmentUrls());
        record.setApprovalTime(context.getApprovalTime());
        record.setDurationSeconds(context.getDurationSeconds());
        record.setPreviousTaskStatus(context.getPreviousTaskStatus());
        record.setCurrentTaskStatus(context.getCurrentTaskStatus());
        record.setBusinessDataSnapshot(context.getBusinessDataSnapshot());
        record.setTenantId(context.getTenantId());
        record.setCreateUserId(
                context.getApproverId() != null ? context.getApproverId().toString() : null);

        approvalRecordsMapper.insert(record);

        // 更新流程实例视图中的当前任务状态
        ProcessInstanceUpdateContext updateContext =
                ProcessInstanceUpdateContext.builder()
                        .currentTaskId(context.getTaskId())
                        .currentTaskName(context.getNodeName())
                        .status(determineProcessStatus(context))
                        .build();
        personalProcessQueryService.updateProcessInstanceView(
                context.getProcessInstanceId(), updateContext);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchCreateApprovalRecords(List<ApprovalActionContext> contexts) {

        if (contexts.isEmpty()) {
            return;
        }

        // 批量插入
        for (ApprovalActionContext context : contexts) {
            recordApprovalAction(context);
        }
    }

    @Override
    public List<WfProcessApprovalRecords> getApprovalRecordsByProcessInstanceId(
            String processInstanceId) {

        LambdaQueryWrapper<WfProcessApprovalRecords> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WfProcessApprovalRecords::getProcessInstanceId, processInstanceId)
                .orderByAsc(WfProcessApprovalRecords::getApprovalTime);
        return approvalRecordsMapper.selectList(wrapper);
    }

    @Override
    public List<WfProcessApprovalRecords> getApprovalRecordsByApprover(
            Long approverId, String processInstanceId) {

        LambdaQueryWrapper<WfProcessApprovalRecords> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WfProcessApprovalRecords::getApproverId, approverId)
                .eq(WfProcessApprovalRecords::getProcessInstanceId, processInstanceId)
                .orderByDesc(WfProcessApprovalRecords::getApprovalTime);
        return approvalRecordsMapper.selectList(wrapper);
    }

    @Override
    public List<WfProcessApprovalRecords> getPendingApprovalRecordsByApprover(Long approverId) {

        LambdaQueryWrapper<WfProcessApprovalRecords> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WfProcessApprovalRecords::getApproverId, approverId)
                .in(WfProcessApprovalRecords::getCurrentTaskStatus, "ASSIGNED", "CREATED")
                .orderByDesc(WfProcessApprovalRecords::getCreateTime);
        return approvalRecordsMapper.selectList(wrapper);
    }

    @Override
    public List<WfProcessApprovalRecords> getApprovedRecordsByApprover(Long approverId) {

        LambdaQueryWrapper<WfProcessApprovalRecords> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WfProcessApprovalRecords::getApproverId, approverId)
                .in(
                        WfProcessApprovalRecords::getApprovalAction,
                        "APPROVE",
                        "REJECT",
                        "REDIRECT",
                        "DELEGATE")
                .orderByDesc(WfProcessApprovalRecords::getApprovalTime);
        return approvalRecordsMapper.selectList(wrapper);
    }

    private String determineProcessStatus(ApprovalActionContext context) {
        ApprovalActionEnum action = ApprovalActionEnum.getByCode(context.getApprovalAction());
        switch (action) {
            case REJECT:
                return "REJECTED";
            case TERMINATE:
                return "TERMINATED";
            default:
                return "RUNNING"; // 默认为运行中，实际状态由流程引擎决定
        }
    }
}
