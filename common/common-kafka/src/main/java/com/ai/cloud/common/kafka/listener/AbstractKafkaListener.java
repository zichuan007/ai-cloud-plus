package com.ai.cloud.common.kafka.event;

import java.util.Map;

import org.springframework.kafka.support.Acknowledgment;

import com.ai.cloud.common.kafka.exception.KafkaConsumerException;

/**
 * 抽象Kafka监听器基类 提供统一的错误处理和确认机制
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
public abstract class AbstractKafkaListener {

    /** 处理消息的抽象方法 */
    protected abstract void handleMessage(
            Object message, Map<String, Object> headers, Acknowledgment acknowledgment);

    /** 错误处理方法 */
    protected void handleError(Exception e, Object message, Map<String, Object> headers) {
        throw new KafkaConsumerException(
                (String) headers.get("receivedTopic"), (String) headers.get("key"), message, e);
    }

    /** 处理消息的通用方法 */
    protected void processMessage(
            Object message, Map<String, Object> headers, Acknowledgment acknowledgment) {
        try {
            handleMessage(message, headers, acknowledgment);
            acknowledgment.acknowledge();
        } catch (Exception e) {
            handleError(e, message, headers);
            throw e;
        }
    }
}
