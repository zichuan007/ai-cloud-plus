package com.ai.cloud.workflow.service.impl;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.ai.cloud.workflow.api.dto.ApprovalActionContext;
import com.ai.cloud.workflow.dao.entity.WfApprovalRecord;
import com.ai.cloud.workflow.dao.mapper.WfApprovalRecordMapper;
import com.ai.cloud.workflow.service.ApprovalRecordService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 审批记录服务实现类
 *
 * @author libin
 * @version V2.0.0
 * @since 2026-05-03
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ApprovalRecordServiceImpl implements ApprovalRecordService {

    private final WfApprovalRecordMapper approvalRecordMapper;

    @Override
    public void recordApprovalAction(ApprovalActionContext context) {
        WfApprovalRecord record = new WfApprovalRecord();
        record.setProcessInstanceId(context.getProcessInstanceId());
        record.setTaskId(context.getTaskId());
        record.setNodeDefKey(context.getNodeId());
        record.setNodeName(context.getNodeName());
        record.setOperatorId(
                context.getApproverId() != null ? context.getApproverId().toString() : null);
        record.setOperatorName(context.getApproverName());
        record.setAction(context.getApprovalAction());
        record.setComment(context.getApprovalComment());
        record.setActionTime(
                context.getApprovalTime() != null
                        ? context.getApprovalTime()
                        : LocalDateTime.now());
        record.setFlowType("NORMAL");
        record.setTenantId(context.getTenantId() != null ? context.getTenantId().toString() : null);
        record.setDeleteFlag(0);
        record.setValidStatus(1);

        approvalRecordMapper.insert(record);
        log.info(
                "审批记录已保存: processInstanceId={}, action={}",
                context.getProcessInstanceId(),
                context.getApprovalAction());
    }
}
