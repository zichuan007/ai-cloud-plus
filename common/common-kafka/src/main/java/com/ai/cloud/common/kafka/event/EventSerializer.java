package com.ai.cloud.common.kafka.event;

/**
 * 事件序列化器接口
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
public interface EventSerializer {

    /** 序列化事件 */
    byte[] serialize(Object event);

    /** 反序列化事件 */
    Object deserialize(byte[] data, String eventType);

    /** 反序列化事件（带版本） */
    Object deserialize(byte[] data, String eventType, String version);

    /** 获取事件类型 */
    String getEventType(Object event);

    /** 获取事件版本 */
    String getEventVersion(Object event);
}
