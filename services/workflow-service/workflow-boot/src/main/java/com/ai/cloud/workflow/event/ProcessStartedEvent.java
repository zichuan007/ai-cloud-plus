package com.ai.cloud.workflow.event;

import org.springframework.context.ApplicationEvent;

import lombok.Getter;

/** 流程启动事件 */
@Getter
public class ProcessStartedEvent extends ApplicationEvent {
    private final String processInstanceId;
    private final Long initiatorId;
    private final String initiatorName;
    private final Long tenantId;

    public ProcessStartedEvent(
            Object source,
            String processInstanceId,
            Long initiatorId,
            String initiatorName,
            Long tenantId) {
        super(source);
        this.processInstanceId = processInstanceId;
        this.initiatorId = initiatorId;
        this.initiatorName = initiatorName;
        this.tenantId = tenantId;
    }
}
