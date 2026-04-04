package com.ai.cloud.common.kafka.event;

import java.util.Map;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.messaging.MessageHeaders;

import com.ai.cloud.common.kafka.config.KafkaProperties;
import com.ai.cloud.common.kafka.exception.DeadLetterQueueException;

/**
 * 死信队列处理器
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
public class DeadLetterQueueHandler {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final KafkaProperties.DlqProperties dlqProperties;

    public DeadLetterQueueHandler(
            KafkaTemplate<String, Object> kafkaTemplate,
            KafkaProperties.DlqProperties dlqProperties) {
        this.kafkaTemplate = kafkaTemplate;
        this.dlqProperties = dlqProperties;
    }

    /** 将失败消息发送到死信队列 */
    public void sendToDlq(
            String originalTopic, Object message, Exception exception, int retryCount) {
        if (!dlqProperties.isEnabled()) {
            // 如果DLQ未启用，则抛出异常
            throw new DeadLetterQueueException(originalTopic, null, message, exception);
        }

        try {
            // 构造死信队列Topic名称
            String dlqTopic = originalTopic + dlqProperties.getSuffix();

            // 构造DLQ消息头
            org.springframework.messaging.MessageHeaders headers =
                    new MessageHeaders(
                            Map.of(
                                    "original-topic",
                                    originalTopic,
                                    "dlq-reason",
                                    exception.getMessage(),
                                    "retry-count",
                                    retryCount,
                                    "failed-at",
                                    System.currentTimeMillis()));

            // 发送到死信队列
            kafkaTemplate.send(dlqTopic, null, message);
        } catch (Exception dlqException) {
            throw new DeadLetterQueueException(
                    originalTopic,
                    originalTopic + dlqProperties.getSuffix(),
                    message,
                    dlqException);
        }
    }

    /** 从死信队列重处理消息 */
    public boolean retryFromDlq(String dlqMessageId) {
        // 这里通常会从DLQ中读取消息然后重新发送回原Topic
        // 由于我们不能直接从Kafka读取特定消息，所以这个功能比较复杂
        // 实现方式通常是外部工具或定时任务来处理DLQ中的消息
        throw new UnsupportedOperationException(
                "Retry from DLQ is not implemented. Use external tools for DLQ message"
                        + " processing.");
    }
}
