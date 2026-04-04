package com.ai.cloud.common.kafka.event;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.kafka.support.Acknowledgment;

import com.ai.cloud.common.kafka.exception.KafkaConsumerException;

/**
 * 默认事件路由器实现
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
public class DefaultEventRouter implements EventRouter {

    private final Map<Class<?>, EventHandler<Object>> handlers = new ConcurrentHashMap<>();

    @Override
    @SuppressWarnings("unchecked")
    public void route(Object event, Map<String, Object> headers, Acknowledgment acknowledgment) {
        Class<?> eventType = event.getClass();
        EventHandler<Object> handler = handlers.get(eventType);

        if (handler != null) {
            try {
                handler.handle(event, headers, acknowledgment);
            } catch (Exception e) {
                throw new KafkaConsumerException(
                        (String) headers.get("receivedTopic"),
                        (String) headers.get("key"),
                        event,
                        e);
            }
        } else {
            throw new IllegalArgumentException(
                    "No handler registered for event type: " + eventType.getName());
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> void registerHandler(Class<T> eventType, EventHandler<T> handler) {
        handlers.put(eventType, (EventHandler<Object>) handler);
    }
}
