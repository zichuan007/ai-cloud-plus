package com.ai.cloud.common.kafka.exception;

/**
 * 事件序列化异常
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
public class EventSerializationException extends RuntimeException {

    private final Object event;
    private final Class<?> targetClass;

    public EventSerializationException(Object event, Class<?> targetClass, Throwable cause) {
        super(
                String.format(
                        "Event serialization failed: event=%s, targetClass=%s",
                        event.getClass().getSimpleName(), targetClass.getSimpleName()),
                cause);
        this.event = event;
        this.targetClass = targetClass;
    }

    public Object getEvent() {
        return event;
    }

    public Class<?> getTargetClass() {
        return targetClass;
    }
}
