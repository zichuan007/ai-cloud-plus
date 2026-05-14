package com.ai.cloud.workflow.event;

import org.springframework.context.ApplicationEvent;

import lombok.Getter;

/**
 * 任务完成事件 用于解耦 Flowable 引擎事件与业务逻辑，支持 Spring 事件总线机制
 *
 * @author libin
 * @version V1.0
 * @since 2026-05-02
 */
@Getter
public class TaskCompletedEvent extends ApplicationEvent {

    private final String taskId;
    private final String taskDefinitionKey;
    private final String taskName;
    private final String processInstanceId;
    private final String processDefinitionKey;
    private final String assignee;

    public TaskCompletedEvent(
            Object source,
            String taskId,
            String taskDefinitionKey,
            String taskName,
            String processInstanceId,
            String processDefinitionKey,
            String assignee) {
        super(source);
        this.taskId = taskId;
        this.taskDefinitionKey = taskDefinitionKey;
        this.taskName = taskName;
        this.processInstanceId = processInstanceId;
        this.processDefinitionKey = processDefinitionKey;
        this.assignee = assignee;
    }
}
