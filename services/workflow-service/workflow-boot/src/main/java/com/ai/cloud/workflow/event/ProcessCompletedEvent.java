package com.ai.cloud.workflow.event;

import org.springframework.context.ApplicationEvent;

import lombok.Getter;

/**
 * 流程完成事件 用于解耦 Flowable 引擎事件与业务逻辑，支持 Spring 事件总线机制
 *
 * @author libin
 * @version V1.0
 * @since 2026-05-02
 */
@Getter
public class ProcessCompletedEvent extends ApplicationEvent {

    private final String processInstanceId;
    private final String processDefinitionKey;

    public ProcessCompletedEvent(
            Object source, String processInstanceId, String processDefinitionKey) {
        super(source);
        this.processInstanceId = processInstanceId;
        this.processDefinitionKey = processDefinitionKey;
    }
}
