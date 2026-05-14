package com.ai.cloud.workflow.event;

import org.springframework.context.ApplicationEvent;

import lombok.Getter;

/** 流程撤回事件 */
@Getter
public class ProcessRecalledEvent extends ApplicationEvent {
    private final String processInstanceId;
    private final Long initiatorId;
    private final String reason;

    public ProcessRecalledEvent(
            Object source, String processInstanceId, Long initiatorId, String reason) {
        super(source);
        this.processInstanceId = processInstanceId;
        this.initiatorId = initiatorId;
        this.reason = reason;
    }
}
