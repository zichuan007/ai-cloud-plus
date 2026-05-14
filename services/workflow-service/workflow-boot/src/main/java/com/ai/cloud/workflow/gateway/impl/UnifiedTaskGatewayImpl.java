package com.ai.cloud.workflow.gateway.impl;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.ai.cloud.workflow.common.exception.WorkflowException;
import com.ai.cloud.workflow.dao.entity.WfUnifiedTask;
import com.ai.cloud.workflow.dao.mapper.WfUnifiedTaskMapper;
import com.ai.cloud.workflow.gateway.UnifiedTaskGateway;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 统一待办网关实现类
 *
 * @author libin
 * @version V2.1.0
 * @since 2026-05-04
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class UnifiedTaskGatewayImpl implements UnifiedTaskGateway {

    private final WfUnifiedTaskMapper unifiedTaskMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void syncTask(WfUnifiedTask task) {
        // 1. 幂等性检查：根据 appCode + bizTaskId 查找
        LambdaQueryWrapper<WfUnifiedTask> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper
                .eq(WfUnifiedTask::getAppCode, task.getAppCode())
                .eq(WfUnifiedTask::getBizTaskId, task.getBizTaskId())
                .eq(WfUnifiedTask::getDeleteFlag, 0);
        WfUnifiedTask existing = unifiedTaskMapper.selectOne(queryWrapper);

        if (existing != null) {
            // 更新现有记录
            task.setId(existing.getId());
            task.setCreateTime(existing.getCreateTime());
            unifiedTaskMapper.updateById(task);
            log.info("更新待办任务: appCode={}, bizTaskId={}", task.getAppCode(), task.getBizTaskId());
        } else {
            // 插入新记录
            task.setCreateTime(
                    task.getCreateTime() != null ? task.getCreateTime() : LocalDateTime.now());
            task.setDeleteFlag(0);
            task.setValidStatus(1);
            unifiedTaskMapper.insert(task);
            log.info("创建待办任务: appCode={}, bizTaskId={}", task.getAppCode(), task.getBizTaskId());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchSyncTasks(List<WfUnifiedTask> tasks) {
        for (WfUnifiedTask task : tasks) {
            syncTask(task);
        }
    }

    @Override
    public List<WfUnifiedTask> queryPendingTasks(
            String assigneeId, String appCode, int page, int size) {
        LambdaQueryWrapper<WfUnifiedTask> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper
                .eq(WfUnifiedTask::getAssigneeId, assigneeId)
                .eq(WfUnifiedTask::getStatus, "PENDING")
                .eq(appCode != null, WfUnifiedTask::getAppCode, appCode)
                .eq(WfUnifiedTask::getDeleteFlag, 0)
                .orderByDesc(WfUnifiedTask::getPriority)
                .orderByAsc(WfUnifiedTask::getDueTime)
                .orderByDesc(WfUnifiedTask::getCreateTime);

        Page<WfUnifiedTask> pageParam = new Page<>(page, size);
        return unifiedTaskMapper.selectPage(pageParam, queryWrapper).getRecords();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void quickApprove(
            String appCode, String bizTaskId, String action, String comment, String operatorId) {
        LambdaQueryWrapper<WfUnifiedTask> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper
                .eq(WfUnifiedTask::getAppCode, appCode)
                .eq(WfUnifiedTask::getBizTaskId, bizTaskId)
                .eq(WfUnifiedTask::getDeleteFlag, 0);
        WfUnifiedTask task = unifiedTaskMapper.selectOne(queryWrapper);

        if (task == null) {
            throw new WorkflowException("待办任务不存在: " + bizTaskId);
        }

        if (!"PENDING".equals(task.getStatus())) {
            throw new WorkflowException("待办任务状态不允许审批: " + task.getStatus());
        }

        task.setStatus("COMPLETED".equals(action) ? "COMPLETED" : "CANCELED");
        task.setFinishTime(LocalDateTime.now());
        task.setRemark(comment);
        unifiedTaskMapper.updateById(task);

        log.info("快捷审批完成: appCode={}, bizTaskId={}, action={}", appCode, bizTaskId, action);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelTask(String appCode, String bizTaskId, String reason) {
        LambdaQueryWrapper<WfUnifiedTask> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper
                .eq(WfUnifiedTask::getAppCode, appCode)
                .eq(WfUnifiedTask::getBizTaskId, bizTaskId)
                .eq(WfUnifiedTask::getDeleteFlag, 0);
        WfUnifiedTask task = unifiedTaskMapper.selectOne(queryWrapper);

        if (task != null) {
            task.setStatus("CANCELED");
            task.setRemark(reason);
            unifiedTaskMapper.updateById(task);
            log.info("取消待办任务: appCode={}, bizTaskId={}", appCode, bizTaskId);
        }
    }
}
