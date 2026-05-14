package com.ai.cloud.workflow.listener;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import com.ai.cloud.workflow.common.constant.WorkflowConstants;
import com.ai.cloud.workflow.common.enums.TaskStatusEnum;
import com.ai.cloud.workflow.dao.entity.WfTask;
import com.ai.cloud.workflow.dao.mapper.WfTaskMapper;
import com.ai.cloud.workflow.event.TaskCompletedEvent;
import com.ai.cloud.workflow.event.TaskCreatedEvent;
import com.ai.cloud.workflow.gateway.ProcessEngineGateway;
import com.ai.cloud.workflow.gateway.dto.TaskDetail;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 任务数据同步监听器 职责：监听任务事件，异步同步 Flowable 数据到 wf_task 业务视图
 *
 * @author libin
 * @version V2.1.0
 * @since 2026-05-03
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TaskSyncListener {

    private final WfTaskMapper taskMapper;
    private final ProcessEngineGateway gateway;

    @EventListener
    public void onTaskCreated(TaskCreatedEvent event) {
        syncTaskCreated(event.getTaskId());
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onTaskCompleted(TaskCompletedEvent event) {
        syncTaskCompleted(event.getTaskId());
    }

    /** 同步任务创建数据 */
    private void syncTaskCreated(String taskId) {
        try {
            TaskDetail detail = gateway.getTask(taskId);
            if (detail == null) {
                log.warn("任务不存在，跳过同步: taskId={}", taskId);
                return;
            }

            WfTask entity = buildTaskEntity(detail);
            entity.setStatus(TaskStatusEnum.PENDING.getCode());

            LambdaQueryWrapper<WfTask> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(WfTask::getTaskId, taskId);
            WfTask existing = taskMapper.selectOne(queryWrapper);

            if (existing != null) {
                entity.setId(existing.getId());
                taskMapper.updateById(entity);
                log.debug("更新任务视图(创建): taskId={}", taskId);
            } else {
                entity.setDeleteFlag(WorkflowConstants.FLAG_NORMAL);
                entity.setValidStatus(WorkflowConstants.FLAG_NORMAL);
                taskMapper.insert(entity);
                log.debug("插入任务视图(创建): taskId={}", taskId);
            }
        } catch (Exception e) {
            log.error("同步任务创建数据失败: taskId={}", taskId, e);
        }
    }

    /** 同步任务完成数据 */
    private void syncTaskCompleted(String taskId) {
        try {
            LambdaQueryWrapper<WfTask> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(WfTask::getTaskId, taskId);
            WfTask existing = taskMapper.selectOne(queryWrapper);

            if (existing != null) {
                existing.setStatus(TaskStatusEnum.COMPLETED.getCode());
                existing.setFinishTime(java.time.LocalDateTime.now());
                if (existing.getCreateTime() != null) {
                    existing.setDurationSeconds(
                            (int)
                                    java.time.Duration.between(
                                                    existing.getCreateTime(),
                                                    existing.getFinishTime())
                                            .getSeconds());
                }
                taskMapper.updateById(existing);
                log.debug("更新任务视图(完成): taskId={}", taskId);
            }
        } catch (Exception e) {
            log.error("同步任务完成数据失败: taskId={}", taskId, e);
        }
    }

    private WfTask buildTaskEntity(TaskDetail detail) {
        WfTask entity = new WfTask();
        entity.setTaskId(detail.getTaskId());
        entity.setProcessInstanceId(detail.getProcessInstanceId());
        entity.setProcessDefKey(detail.getProcessDefinitionKey());
        entity.setNodeDefKey(detail.getTaskDefinitionKey());
        entity.setNodeName(detail.getTaskName());
        entity.setAssigneeId(detail.getAssignee());
        entity.setCreateTime(detail.getCreateTime());
        entity.setTenantId(detail.getTenantId());
        return entity;
    }
}
