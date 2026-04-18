package com.ai.cloud.common.log.event;

import org.springframework.context.ApplicationEvent;

import com.ai.cloud.common.log.model.OperationLogRecord;

import lombok.Getter;

/**
 * 操作日志事件
 * 用于解耦切面与具体的日志存储实现（如 Kafka、DB）
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-18
 */
@Getter
public class OperationLogEvent extends ApplicationEvent {

    private final OperationLogRecord logRecord;

    public OperationLogEvent(Object source, OperationLogRecord logRecord) {
        super(source);
        this.logRecord = logRecord;
    }
}
