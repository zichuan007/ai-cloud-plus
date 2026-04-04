package com.ai.cloud.common.kafka.event;

import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * 默认事件序列化器实现
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
public class DefaultEventSerializer implements EventSerializer {

    private final ObjectMapper objectMapper;

    public DefaultEventSerializer(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public byte[] serialize(Object event) {
        try {
            return objectMapper.writeValueAsBytes(event);
        } catch (Exception e) {
            throw new com.ai.cloud.common.kafka.exception.EventSerializationException(
                    event, byte[].class, e);
        }
    }

    @Override
    public Object deserialize(byte[] data, String eventType) {
        try {
            Class<?> clazz = Class.forName(eventType);
            return objectMapper.readValue(data, clazz);
        } catch (Exception e) {
            throw new com.ai.cloud.common.kafka.exception.EventSerializationException(
                    null, Object.class, e);
        }
    }

    @Override
    public Object deserialize(byte[] data, String eventType, String version) {
        // 版本控制逻辑可以在这里实现
        // 当前简化处理，忽略版本
        return deserialize(data, eventType);
    }

    @Override
    public String getEventType(Object event) {
        return event.getClass().getName();
    }

    @Override
    public String getEventVersion(Object event) {
        // 从注解获取版本信息
        EventVersion annotation = event.getClass().getAnnotation(EventVersion.class);
        return annotation != null ? annotation.value() : "1.0";
    }
}
