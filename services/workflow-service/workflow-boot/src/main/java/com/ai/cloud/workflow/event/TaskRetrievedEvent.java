package com.ai.cloud.workflow.event;

import org.springframework.context.ApplicationEvent;

import lombok.Getter;

/** 任务拿回事件 */
@Getter
public class TaskRetrievedEvent extends ApplicationEvent {
    private final String taskId;
    private final String processInstanceId;
    private final String nodeDefKey;
    private final String nodeName;
    private final Long approverId;

    public TaskRetrievedEvent(
            Object source,
            String taskId,
            String processInstanceId,
            String nodeDefKey,
            String nodeName,
            Long approverId) {
        super(source);
        this.taskId = taskId;
        this.processInstanceId = processInstanceId;
        this.nodeDefKey = nodeDefKey;
        this.nodeName = nodeName;
        this.approverId = approverId;
    }
}
