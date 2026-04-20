package com.ai.cloud.workflow.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import com.ai.cloud.workflow.api.dto.ProcessInstanceCompletionContext;
import com.ai.cloud.workflow.api.dto.ProcessInstanceUpdateContext;
import com.ai.cloud.workflow.dao.entity.WfProcessInstancesView;
import com.ai.cloud.workflow.dao.mapper.WfProcessInstancesViewMapper;
import com.ai.cloud.workflow.service.ProcessInstanceViewService;

import lombok.RequiredArgsConstructor;

/**
 * 流程实例视图服务实现类 提供流程实例视图查询等业务逻辑
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Service
@RequiredArgsConstructor
public class ProcessInstanceViewServiceImpl implements ProcessInstanceViewService {

    private final WfProcessInstancesViewMapper processInstanceViewMapper;

    @Override
    public List<WfProcessInstancesView> queryProcessInstances(
            Long userId, Long tenantId, String processDefinitionKey, String status) {
        LambdaQueryWrapper<WfProcessInstancesView> wrapper = new LambdaQueryWrapper<>();
        if (userId != null) {
            wrapper.eq(WfProcessInstancesView::getInitiatorId, userId);
        }
        if (tenantId != null) {
            wrapper.eq(WfProcessInstancesView::getTenantId, tenantId);
        }
        if (processDefinitionKey != null) {
            wrapper.eq(WfProcessInstancesView::getProcessDefinitionKey, processDefinitionKey);
        }
        if (status != null) {
            wrapper.eq(WfProcessInstancesView::getStatus, status);
        }
        wrapper.orderByDesc(WfProcessInstancesView::getCreateTime);
        return processInstanceViewMapper.selectList(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateProcessInstanceView(
            String processInstanceId, ProcessInstanceUpdateContext context) {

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
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateProcessInstanceStatus(ProcessInstanceUpdateContext context) {
        if (context.getProcessInstanceId() == null) {
            return false;
        }

        LambdaQueryWrapper<WfProcessInstancesView> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WfProcessInstancesView::getProcessInstanceId, context.getProcessInstanceId());

        WfProcessInstancesView updateView = new WfProcessInstancesView();
        if (context.getStatus() != null) {
            updateView.setStatus(context.getStatus());
        }
        if (context.getProgressPercentage() != null) {
            updateView.setProgressPercentage(context.getProgressPercentage());
        }

        return processInstanceViewMapper.update(updateView, wrapper) > 0;
    }

    @Override
    public WfProcessInstancesView getByProcessInstanceId(String processInstanceId) {
        return getProcessInstanceViewById(processInstanceId);
    }

    @Override
    public WfProcessInstancesView getProcessInstanceViewById(String processInstanceId) {

        LambdaQueryWrapper<WfProcessInstancesView> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WfProcessInstancesView::getProcessInstanceId, processInstanceId);
        return processInstanceViewMapper.selectOne(wrapper);
    }

    @Override
    public List<WfProcessInstancesView> getProcessInstanceViewsByInitiator(
            Long initiatorId, Long tenantId) {

        LambdaQueryWrapper<WfProcessInstancesView> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WfProcessInstancesView::getInitiatorId, initiatorId)
                .eq(WfProcessInstancesView::getTenantId, tenantId)
                .orderByDesc(WfProcessInstancesView::getCreateTime);
        return processInstanceViewMapper.selectList(wrapper);
    }

    @Override
    public List<WfProcessInstancesView> getPendingProcessInstanceViewsByApprover(
            Long approverId, Long tenantId) {

        LambdaQueryWrapper<WfProcessInstancesView> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(WfProcessInstancesView::getCurrentAssigneeIds, approverId.toString())
                .eq(WfProcessInstancesView::getTenantId, tenantId)
                .eq(WfProcessInstancesView::getStatus, "RUNNING")
                .orderByDesc(WfProcessInstancesView::getCreateTime);
        return processInstanceViewMapper.selectList(wrapper);
    }

    @Override
    public void completeProcessInstanceView(
            String processInstanceId, ProcessInstanceCompletionContext context) {
        LambdaQueryWrapper<WfProcessInstancesView> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WfProcessInstancesView::getProcessInstanceId, processInstanceId);

        WfProcessInstancesView updateView = new WfProcessInstancesView();
        updateView.setStatus("COMPLETED");
        if (context.getEndTime() != null) {
            updateView.setEndTime(context.getEndTime());
        }

        processInstanceViewMapper.update(updateView, wrapper);
    }
}
