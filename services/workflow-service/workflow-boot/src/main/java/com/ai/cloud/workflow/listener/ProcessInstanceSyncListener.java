package com.ai.cloud.workflow.listener;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import com.ai.cloud.workflow.common.constant.WorkflowConstants;
import com.ai.cloud.workflow.common.enums.ProcessStatusEnum;
import com.ai.cloud.workflow.dao.entity.WfProcessInstance;
import com.ai.cloud.workflow.dao.mapper.WfProcessInstanceMapper;
import com.ai.cloud.workflow.event.ProcessCompletedEvent;
import com.ai.cloud.workflow.event.TaskCreatedEvent;
import com.ai.cloud.workflow.gateway.ProcessEngineGateway;
import com.ai.cloud.workflow.gateway.dto.ProcessInstanceDetail;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 流程实例数据同步监听器 职责：监听流程事件，异步同步 Flowable 数据到 wf_process_instance 业务视图
 *
 * @author libin
 * @version V2.1.0
 * @since 2026-05-03
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ProcessInstanceSyncListener {

    private final WfProcessInstanceMapper processInstanceMapper;
    private final ProcessEngineGateway gateway;

    @EventListener
    public void onTaskCreated(TaskCreatedEvent event) {
        syncProcessInstance(event.getProcessInstanceId());
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onProcessCompleted(ProcessCompletedEvent event) {
        syncProcessInstance(event.getProcessInstanceId());
    }

    /** 同步流程实例数据到业务视图 */
    private void syncProcessInstance(String processInstanceId) {
        try {
            ProcessInstanceDetail detail = gateway.getProcessInstance(processInstanceId);
            if (detail == null) {
                log.warn("流程实例不存在，跳过同步: processInstanceId={}", processInstanceId);
                return;
            }

            WfProcessInstance entity = buildProcessInstanceEntity(detail, processInstanceId);

            // 查询是否存在，存在则更新，不存在则插入
            LambdaQueryWrapper<WfProcessInstance> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(WfProcessInstance::getProcessInstanceId, processInstanceId);
            WfProcessInstance existing = processInstanceMapper.selectOne(queryWrapper);

            if (existing != null) {
                entity.setId(existing.getId());
                processInstanceMapper.updateById(entity);
                log.debug("更新流程实例视图: processInstanceId={}", processInstanceId);
            } else {
                entity.setDeleteFlag(WorkflowConstants.FLAG_NORMAL);
                entity.setValidStatus(WorkflowConstants.FLAG_NORMAL);
                processInstanceMapper.insert(entity);
                log.debug("插入流程实例视图: processInstanceId={}", processInstanceId);
            }
        } catch (Exception e) {
            log.error("同步流程实例视图失败: processInstanceId={}", processInstanceId, e);
        }
    }

    private WfProcessInstance buildProcessInstanceEntity(
            ProcessInstanceDetail detail, String processInstanceId) {
        WfProcessInstance entity = new WfProcessInstance();
        entity.setProcessInstanceId(detail.getProcessInstanceId());
        entity.setProcessDefKey(detail.getProcessDefinitionKey());
        entity.setBusinessKey(detail.getBusinessKey());

        // Use Enum code for status
        ProcessStatusEnum statusEnum = ProcessStatusEnum.getByCode(detail.getStatus());
        entity.setStatus(
                statusEnum != null ? statusEnum.getCode() : ProcessStatusEnum.RUNNING.getCode());

        entity.setInitiatorId(detail.getStartUserId());
        entity.setStartTime(detail.getStartTime());
        entity.setEndTime(detail.getEndTime());
        entity.setTenantId(detail.getTenantId());

        // 计算耗时
        if (detail.getStartTime() != null) {
            java.time.LocalDateTime endTime =
                    detail.getEndTime() != null
                            ? detail.getEndTime()
                            : java.time.LocalDateTime.now();
            entity.setDurationSeconds(
                    (int) java.time.Duration.between(detail.getStartTime(), endTime).getSeconds());
        }

        // 获取当前节点和处理人 (通过 Gateway 查询活跃任务)
        try {
            var activeTasks = gateway.getActiveTaskEntities(processInstanceId);
            if (!activeTasks.isEmpty()) {
                var firstTask = activeTasks.get(0);
                entity.setCurrentNodeKey(firstTask.getTaskDefinitionKey());
                entity.setCurrentAssignee(firstTask.getAssignee());
            }
        } catch (Exception e) {
            log.debug("获取当前任务信息失败: {}", e.getMessage());
        }

        return entity;
    }
}
