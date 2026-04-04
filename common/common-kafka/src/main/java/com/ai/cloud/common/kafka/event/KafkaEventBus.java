package com.ai.cloud.common.kafka.event;

import java.util.concurrent.CompletableFuture;

import org.springframework.kafka.support.SendResult;

import com.ai.cloud.common.kafka.template.AiKafkaTemplate;
import com.ai.cloud.common.kafka.template.BatchSendResult;

/**
 * Kafka事件总线 提供事件发布和订阅功能
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
public class KafkaEventBus {

    private final AiKafkaTemplate kafkaTemplate;

    public KafkaEventBus(AiKafkaTemplate kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    /** 发布领域事件 */
    public <T extends DomainEvent> CompletableFuture<SendResult<String, Object>> publish(T event) {
        if (event.getEventId() == null) {
            event.setEventId(java.util.UUID.randomUUID().toString());
        }

        if (event.getEventType() == null) {
            event.setEventType(event.getClass().getSimpleName());
        }

        if (event.getOccurredAt() == null) {
            event.setOccurredAt(java.time.Instant.now());
        }

        // 使用事件类型作为Topic名称
        String topic = getTopicFromEventType(event.getClass().getSimpleName());

        return kafkaTemplate.sendAsync(topic, event.getAggregateId(), event);
    }

    /** 批量发布事件 */
    public <T extends DomainEvent> BatchSendResult publishBatch(java.util.List<T> events) {
        // 将相同类型的事件归类到相同的Topic
        java.util.Map<String, java.util.List<T>> eventsByTopic = new java.util.HashMap<>();

        for (T event : events) {
            if (event.getEventId() == null) {
                event.setEventId(java.util.UUID.randomUUID().toString());
            }

            if (event.getEventType() == null) {
                event.setEventType(event.getClass().getSimpleName());
            }

            if (event.getOccurredAt() == null) {
                event.setOccurredAt(java.time.Instant.now());
            }

            String topic = getTopicFromEventType(event.getClass().getSimpleName());
            eventsByTopic.computeIfAbsent(topic, k -> new java.util.ArrayList<>()).add(event);
        }

        BatchSendResult result = new BatchSendResult();

        for (java.util.Map.Entry<String, java.util.List<T>> entry : eventsByTopic.entrySet()) {
            String topic = entry.getKey();
            java.util.List<T> topicEvents = entry.getValue();

            for (T event : topicEvents) {
                result.addFuture(publish(event));
            }
        }

        return result;
    }

    /** 发送命令消息（点对点） */
    public <T extends DomainEvent> CompletableFuture<SendResult<String, Object>> sendCommand(
            String targetService, T command) {
        if (command.getEventId() == null) {
            command.setEventId(java.util.UUID.randomUUID().toString());
        }

        if (command.getEventType() == null) {
            command.setEventType(command.getClass().getSimpleName());
        }

        if (command.getOccurredAt() == null) {
            command.setOccurredAt(java.time.Instant.now());
        }

        // 使用目标服务作为Topic名称
        String topic = "command-" + targetService.toLowerCase();

        return kafkaTemplate.sendAsync(topic, command.getAggregateId(), command);
    }

    /** 从事件类型获取Topic名称 */
    private String getTopicFromEventType(String eventType) {
        // 将驼峰命名转换为小写并用连字符分隔
        // 例如: UserCreatedEvent -> user-created-event
        return eventType.replaceAll("([a-z])([A-Z])", "$1-$2").toLowerCase();
    }

    /** 获取底层KafkaTemplate */
    public AiKafkaTemplate getKafkaTemplate() {
        return kafkaTemplate;
    }
}
