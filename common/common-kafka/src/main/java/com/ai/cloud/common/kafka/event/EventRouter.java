package com.ai.cloud.common.kafka.event;

import java.util.Map;

import org.springframework.kafka.support.Acknowledgment;

/**
 * 事件路由接口 提供事件路由功能
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
public interface EventRouter {

    /** 根据事件类型路由到相应的处理器 */
    void route(Object event, Map<String, Object> headers, Acknowledgment acknowledgment);

    /** 注册事件处理器 */
    <T> void registerHandler(Class<T> eventType, EventHandler<T> handler);

    /** 事件处理器接口 */
    @FunctionalInterface
    interface EventHandler<T> {
        void handle(T event, Map<String, Object> headers, Acknowledgment acknowledgment);
    }
}
