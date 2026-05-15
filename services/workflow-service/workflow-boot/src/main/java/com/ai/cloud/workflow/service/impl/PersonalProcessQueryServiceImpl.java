package com.ai.cloud.workflow.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.ai.cloud.common.core.response.EnhancedResult;
import com.ai.cloud.workflow.api.dto.ProcessInstanceUpdateContext;
import com.ai.cloud.workflow.api.vo.ApprovedQueryRequest;
import com.ai.cloud.workflow.api.vo.ApprovedRecordVO;
import com.ai.cloud.workflow.api.vo.InitiateProcessRequest;
import com.ai.cloud.workflow.api.vo.PendingApprovalVO;
import com.ai.cloud.workflow.api.vo.ProcessInstanceVO;
import com.ai.cloud.workflow.dao.entity.WfApprovalRecord;
import com.ai.cloud.workflow.dao.entity.WfProcessInstance;
import com.ai.cloud.workflow.dao.entity.WfTask;
import com.ai.cloud.workflow.dao.mapper.WfApprovalRecordMapper;
import com.ai.cloud.workflow.dao.mapper.WfProcessInstanceMapper;
import com.ai.cloud.workflow.dao.mapper.WfTaskMapper;
import com.ai.cloud.workflow.service.PersonalProcessQueryService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 个人流程查询服务实现类 (V2.0 完整版)
 *
 * @author libin
 * @version V2.0.0
 * @since 2026-05-03
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PersonalProcessQueryServiceImpl implements PersonalProcessQueryService {

    private final WfProcessInstanceMapper processInstanceMapper;
    private final WfTaskMapper taskMapper;
    private final WfApprovalRecordMapper approvalRecordMapper;

    @Override
    public void createProcessInstanceView(
            String processInstanceId, InitiateProcessRequest request) {
        // 由事件监听器异步同步，此处不实现
    }

    @Override
    public EnhancedResult<List<ProcessInstanceVO>> queryInitiatedProcesses(
            String userId, String processDefKey, String status, int page, int size) {

        LambdaQueryWrapper<WfProcessInstance> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper
                .eq(WfProcessInstance::getInitiatorId, userId)
                .eq(processDefKey != null, WfProcessInstance::getProcessDefKey, processDefKey)
                .eq(status != null, WfProcessInstance::getStatus, status)
                .eq(WfProcessInstance::getDeleteFlag, 0)
                .orderByDesc(WfProcessInstance::getStartTime);

        Page<WfProcessInstance> pageParam = new Page<>(page, size);
        Page<WfProcessInstance> resultPage =
                processInstanceMapper.selectPage(pageParam, queryWrapper);

        List<ProcessInstanceVO> voList =
                resultPage.getRecords().stream()
                        .map(this::convertToProcessInstanceVO)
                        .collect(Collectors.toList());

        return EnhancedResult.successPage(voList, (int) resultPage.getTotal(), page, size);
    }

    @Override
    public EnhancedResult<List<PendingApprovalVO>> queryPendingApprovals(
            String userId, String processDefKey, int page, int size) {

        LambdaQueryWrapper<WfTask> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper
                .eq(WfTask::getAssigneeId, userId)
                .eq(WfTask::getStatus, "PENDING")
                .eq(processDefKey != null, WfTask::getProcessDefKey, processDefKey)
                .eq(WfTask::getDeleteFlag, 0)
                .orderByDesc(WfTask::getCreateTime);

        Page<WfTask> pageParam = new Page<>(page, size);
        Page<WfTask> resultPage = taskMapper.selectPage(pageParam, queryWrapper);

        List<PendingApprovalVO> voList =
                resultPage.getRecords().stream()
                        .map(this::convertToPendingApprovalVO)
                        .collect(Collectors.toList());

        return EnhancedResult.successPage(voList, (int) resultPage.getTotal(), page, size);
    }

    @Override
    public EnhancedResult<List<ApprovedRecordVO>> queryApprovedRecords(
            ApprovedQueryRequest request) {

        LambdaQueryWrapper<WfApprovalRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper
                .eq(WfApprovalRecord::getOperatorId, request.getOperatorId())
                .eq(
                        request.getApprovalAction() != null,
                        WfApprovalRecord::getAction,
                        request.getApprovalAction())
                .eq(WfApprovalRecord::getDeleteFlag, 0)
                .orderByDesc(WfApprovalRecord::getActionTime);

        List<WfApprovalRecord> records = approvalRecordMapper.selectList(queryWrapper);

        List<ApprovedRecordVO> voList =
                records.stream().map(this::convertToApprovedRecordVO).collect(Collectors.toList());

        return EnhancedResult.success(voList);
    }

    @Override
    public void updateProcessInstanceView(
            String processInstanceId, ProcessInstanceUpdateContext context) {
        // 由事件监听器异步同步，此处不实现
    }

    private ProcessInstanceVO convertToProcessInstanceVO(WfProcessInstance entity) {
        ProcessInstanceVO vo = new ProcessInstanceVO();
        vo.setProcessInstanceId(entity.getProcessInstanceId());
        vo.setProcessDefinitionKey(entity.getProcessDefKey());
        vo.setBusinessKey(entity.getBusinessKey());
        try {
            vo.setInitiatorId(
                    entity.getInitiatorId() != null ? Long.valueOf(entity.getInitiatorId()) : null);
        } catch (NumberFormatException e) {
            vo.setInitiatorId(null);
        }
        vo.setInitiatorName(entity.getInitiatorName());
        vo.setStatus(entity.getStatus());
        vo.setStartTime(entity.getStartTime());
        vo.setEndTime(entity.getEndTime());
        vo.setCurrentTaskId(entity.getCurrentNodeKey());
        vo.setCurrentAssigneeIds(entity.getCurrentAssignee());
        return vo;
    }

    private PendingApprovalVO convertToPendingApprovalVO(WfTask entity) {
        PendingApprovalVO vo = new PendingApprovalVO();
        vo.setTaskId(entity.getTaskId());
        vo.setProcessInstanceId(entity.getProcessInstanceId());
        vo.setProcessDefinitionKey(entity.getProcessDefKey());
        vo.setNodeName(entity.getNodeName());
        vo.setCreateTime(entity.getCreateTime());
        return vo;
    }

    private ApprovedRecordVO convertToApprovedRecordVO(WfApprovalRecord entity) {
        ApprovedRecordVO vo = new ApprovedRecordVO();
        vo.setProcessInstanceId(entity.getProcessInstanceId());
        vo.setNodeName(entity.getNodeName());
        vo.setApprovalAction(entity.getAction());
        vo.setApprovalComment(entity.getComment());
        vo.setApprovalTime(entity.getActionTime());
        return vo;
    }
}
