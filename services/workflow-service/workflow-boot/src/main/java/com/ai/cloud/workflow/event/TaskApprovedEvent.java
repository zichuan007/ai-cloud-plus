package com.ai.cloud.workflow.event;

import org.springframework.context.ApplicationEvent;

import lombok.Getter;

/**
 * 任务审批通过事件
 *
 * @author libin
 * @version V2.0.0
 * @since 2026-05-03
 */
@Getter
public class TaskApprovedEvent extends ApplicationEvent {

    private final String taskId;
    private final String processInstanceId;
    private final String nodeDefKey;
    private final String nodeName;
    private final Long approverId;
    private final String approverName;
    private final String comment;
    private final Long tenantId;

    public TaskApprovedEvent(
            Object source,
            String taskId,
            String processInstanceId,
            String nodeDefKey,
            String nodeName,
            Long approverId,
            String approverName,
            String comment,
            Long tenantId) {
        super(source);
        this.taskId = taskId;
        this.processInstanceId = processInstanceId;
        this.nodeDefKey = nodeDefKey;
        this.nodeName = nodeName;
        this.approverId = approverId;
        this.approverName = approverName;
        this.comment = comment;
        this.tenantId = tenantId;
    }
}
