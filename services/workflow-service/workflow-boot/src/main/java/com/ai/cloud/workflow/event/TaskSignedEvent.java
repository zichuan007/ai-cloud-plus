package com.ai.cloud.workflow.event;

import java.util.List;

import org.springframework.context.ApplicationEvent;

import lombok.Getter;

/** 任务加签事件 */
@Getter
public class TaskSignedEvent extends ApplicationEvent {
    private final String taskId;
    private final String processInstanceId;
    private final String nodeDefKey;
    private final String nodeName;
    private final Long approverId;
    private final List<Long> targetUserIds;

    public TaskSignedEvent(
            Object source,
            String taskId,
            String processInstanceId,
            String nodeDefKey,
            String nodeName,
            Long approverId,
            List<Long> targetUserIds) {
        super(source);
        this.taskId = taskId;
        this.processInstanceId = processInstanceId;
        this.nodeDefKey = nodeDefKey;
        this.nodeName = nodeName;
        this.approverId = approverId;
        this.targetUserIds = targetUserIds;
    }
}
