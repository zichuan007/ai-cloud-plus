package com.ai.cloud.workflow.listener;

import org.flowable.common.engine.api.delegate.event.FlowableEngineEntityEvent;
import org.flowable.common.engine.api.delegate.event.FlowableEngineEventType;
import org.flowable.common.engine.api.delegate.event.FlowableEvent;
import org.flowable.common.engine.api.delegate.event.FlowableEventListener;
import org.flowable.engine.runtime.ProcessInstance;
import org.flowable.task.api.Task;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import com.ai.cloud.workflow.event.ProcessCompletedEvent;
import com.ai.cloud.workflow.event.TaskCompletedEvent;
import com.ai.cloud.workflow.event.TaskCreatedEvent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Flowable 事件桥接器 职责：将 Flowable 引擎事件转换为 Spring 应用事件，切断循环依赖链 该组件不依赖任何 Flowable 业务服务，确保引擎初始化阶段不会发生死锁
 *
 * @author libin
 * @version V1.0
 * @since 2026-05-02
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class FlowableEventBridge implements FlowableEventListener {

    private final ApplicationEventPublisher eventPublisher;

    @Override
    public void onEvent(FlowableEvent event) {
        try {
            if (event instanceof FlowableEngineEntityEvent) {
                FlowableEngineEntityEvent entityEvent = (FlowableEngineEntityEvent) event;
                FlowableEngineEventType eventType = (FlowableEngineEventType) entityEvent.getType();

                switch (eventType) {
                    case TASK_CREATED:
                        handleTaskCreated(entityEvent);
                        break;
                    case TASK_COMPLETED:
                        handleTaskCompleted(entityEvent);
                        break;
                    case PROCESS_COMPLETED:
                        handleProcessCompleted(entityEvent);
                        break;
                    default:
                        log.debug("忽略 Flowable 事件类型: {}", eventType);
                        break;
                }
            }
        } catch (Exception e) {
            // 核心防御：防止非业务异常（如 NPE）导致 Flowable 引擎线程崩溃
            log.error("Flowable 事件处理异常: type={}, error={}", event.getType(), e.getMessage(), e);
            // isFailOnException 返回 true，异常会阻断流程
            throw e;
        }
    }

    private void handleTaskCreated(FlowableEngineEntityEvent entityEvent) {
        Object entity = entityEvent.getEntity();
        if (entity instanceof Task) {
            Task task = (Task) entity;
            log.debug(
                    "捕获 Flowable 任务创建事件并转发: taskId={}, taskDefKey={}",
                    task.getId(),
                    task.getTaskDefinitionKey());
            // Task 没有 processDefinitionKey，传 null，由监听器按需查询
            eventPublisher.publishEvent(
                    new TaskCreatedEvent(
                            this,
                            task.getId(),
                            task.getTaskDefinitionKey(),
                            task.getName(),
                            task.getProcessInstanceId(),
                            null,
                            task.getAssignee()));
        }
    }

    private void handleTaskCompleted(FlowableEngineEntityEvent entityEvent) {
        Object entity = entityEvent.getEntity();
        if (entity instanceof Task) {
            Task task = (Task) entity;
            log.debug(
                    "捕获 Flowable 任务完成事件并转发: taskId={}, assignee={}",
                    task.getId(),
                    task.getAssignee());
            eventPublisher.publishEvent(
                    new TaskCompletedEvent(
                            this,
                            task.getId(),
                            task.getTaskDefinitionKey(),
                            task.getName(),
                            task.getProcessInstanceId(),
                            null,
                            task.getAssignee()));
        }
    }

    private void handleProcessCompleted(FlowableEngineEntityEvent entityEvent) {
        Object entity = entityEvent.getEntity();
        String processDefinitionKey = null;
        if (entity instanceof ProcessInstance) {
            processDefinitionKey = ((ProcessInstance) entity).getProcessDefinitionKey();
        }
        log.debug(
                "捕获 Flowable 流程完成事件并转发: processInstanceId={}", entityEvent.getProcessInstanceId());
        eventPublisher.publishEvent(
                new ProcessCompletedEvent(
                        this, entityEvent.getProcessInstanceId(), processDefinitionKey));
    }

    @Override
    public boolean isFailOnException() {
        // 返回 true，事件处理失败时阻断流程，保证数据一致性
        return true;
    }

    @Override
    public boolean isFireOnTransactionLifecycleEvent() {
        return false;
    }

    @Override
    public String getOnTransaction() {
        return null;
    }
}
