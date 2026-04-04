package com.ai.cloud.demo.kafka;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.ai.cloud.common.kafka.event.DomainEvent;
import com.ai.cloud.common.kafka.event.KafkaEventBus;
import com.ai.cloud.common.kafka.template.AiKafkaTemplate;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Kafka Starter 使用演示
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Component
public class KafkaDemo implements CommandLineRunner {

    @Autowired private AiKafkaTemplate aiKafkaTemplate;

    @Autowired private KafkaEventBus kafkaEventBus;

    @Override
    public void run(String... args) throws Exception {

        System.out.println("=== Kafka Starter 演示 ===");

        // 1. 基础消息发送
        System.out.println("1. 发送基础消息...");
        aiKafkaTemplate
                .sendAsync("test-topic", "key1", "Hello Kafka Starter!")
                .whenComplete(
                        (result, throwable) -> {
                            if (throwable != null) {
                                System.err.println("发送失败: " + throwable.getMessage());
                            } else {
                                System.out.println("发送成功: " + result.getRecordMetadata());
                            }
                        });

        // 2. 带自定义Headers的消息
        System.out.println("2. 发送带自定义Headers的消息...");
        java.util.Map<String, String> headers = new java.util.HashMap<>();
        headers.put("custom-header", "custom-value");
        headers.put("message-type", "demo");

        aiKafkaTemplate
                .sendAsync("demo-topic", "demo-key", "Demo message with headers", headers)
                .whenComplete(
                        (result, throwable) -> {
                            if (throwable != null) {
                                System.err.println("发送失败: " + throwable.getMessage());
                            } else {
                                System.out.println("发送成功: " + result.getRecordMetadata());
                            }
                        });

        // 3. 发送领域事件
        System.out.println("3. 发布领域事件...");
        UserCreatedEvent event = new UserCreatedEvent();
        event.setEventId(java.util.UUID.randomUUID().toString());
        event.setEventType("USER_CREATED");
        event.setAggregateId("123");
        event.setOccurredAt(java.time.Instant.now());
        event.setUserId("456");
        event.setTenantId("tenant1");
        event.setUsername("testuser");
        event.setEmail("test@example.com");

        kafkaEventBus
                .publish(event)
                .whenComplete(
                        (result, throwable) -> {
                            if (throwable != null) {
                                System.err.println("事件发布失败: " + throwable.getMessage());
                            } else {
                                System.out.println("事件发布成功: " + result.getRecordMetadata());
                            }
                        });

        // 4. 批量发送
        System.out.println("4. 批量发送消息...");
        java.util.List<com.ai.cloud.common.kafka.template.KafkaMessage<String, Object>> messages =
                java.util.Arrays.asList(
                        com.ai.cloud.common.kafka.template.KafkaMessage.of(
                                "batch-key1", "Batch message 1"),
                        com.ai.cloud.common.kafka.template.KafkaMessage.of(
                                "batch-key2", "Batch message 2"),
                        com.ai.cloud.common.kafka.template.KafkaMessage.of(
                                "batch-key3", "Batch message 3"));

        com.ai.cloud.common.kafka.template.BatchSendResult batchResult =
                aiKafkaTemplate.sendBatch("batch-topic", messages);

        // 等待所有消息发送完成
        batchResult.waitForAll();
        System.out.println(
                "批量发送完成，成功: "
                        + batchResult.getSuccessCount()
                        + ", 失败: "
                        + batchResult.getFailureCount());

        System.out.println("=== Kafka Starter 演示完成 ===");
    }

    /** 用户创建事件示例 */
    @Data
    @EqualsAndHashCode(callSuper = true)
    public static class UserCreatedEvent extends DomainEvent {

        private String username;
        private String email;
        private String phone;
    }
}
