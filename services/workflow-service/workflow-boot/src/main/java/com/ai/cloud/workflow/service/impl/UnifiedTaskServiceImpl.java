package com.ai.cloud.workflow.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ai.cloud.workflow.api.dto.QuickApproveRequest;
import com.ai.cloud.workflow.api.dto.TaskSyncRequest;
import com.ai.cloud.workflow.dao.entity.WfUnifiedTask;
import com.ai.cloud.workflow.gateway.UnifiedTaskGateway;
import com.ai.cloud.workflow.service.UnifiedTaskService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 统一待办服务实现类
 *
 * @author libin
 * @version V2.1.0
 * @since 2026-05-04
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UnifiedTaskServiceImpl implements UnifiedTaskService {

    private final UnifiedTaskGateway gateway;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void syncTask(TaskSyncRequest request) {
        WfUnifiedTask entity = convertToEntity(request);
        gateway.syncTask(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchSyncTasks(List<TaskSyncRequest> requests) {
        List<WfUnifiedTask> entities =
                requests.stream().map(this::convertToEntity).collect(Collectors.toList());
        gateway.batchSyncTasks(entities);
    }

    @Override
    public List<WfUnifiedTask> queryPendingTasks(
            String assigneeId, String appCode, int page, int size) {
        return gateway.queryPendingTasks(assigneeId, appCode, page, size);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void quickApprove(String appCode, String bizTaskId, QuickApproveRequest request) {
        gateway.quickApprove(
                appCode,
                bizTaskId,
                request.getAction(),
                request.getComment(),
                request.getOperatorId());
        // TODO: 触发异步回调给业务系统
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelTask(String appCode, String bizTaskId, String reason) {
        gateway.cancelTask(appCode, bizTaskId, reason);
    }

    private WfUnifiedTask convertToEntity(TaskSyncRequest req) {
        WfUnifiedTask entity = new WfUnifiedTask();
        entity.setAppCode(req.getAppCode());
        entity.setBizTaskId(req.getBizTaskId());
        entity.setBizType(req.getBizType());
        entity.setTitle(req.getTitle());
        entity.setSummary(req.getSummary());
        entity.setAssigneeId(req.getAssigneeId());
        entity.setAssigneeName(req.getAssigneeName());
        entity.setStatus(req.getStatus());
        entity.setPriority(req.getPriority());
        entity.setBizDetailUrl(req.getBizDetailUrl());
        entity.setSupportQuickApprove(req.getSupportQuickApprove() ? 1 : 0);
        entity.setDueTime(req.getDueTime());
        entity.setCreateTime(
                req.getCreateTime() != null ? req.getCreateTime() : LocalDateTime.now());
        return entity;
    }
}
