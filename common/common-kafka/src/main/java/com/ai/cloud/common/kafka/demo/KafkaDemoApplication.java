package com.ai.cloud.demo.kafka;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import com.ai.cloud.common.kafka.template.AiKafkaTemplate;

/**
 * Kafka Starter 使用演示应用 展示如何在Spring Boot应用中使用Kafka Starter
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@SpringBootApplication
public class KafkaDemoApplication {

    public static void main(String[] args) {

        SpringApplication.run(KafkaDemoApplication.class, args);

        System.out.println("\n=== Kafka Starter 使用演示 ===");
        System.out.println("1. 依赖注入 AiKafkaTemplate 和 KafkaEventBus");
        System.out.println("2. 配置文件 application.yml 中配置 ai.cloud.kafka.* 属性");
        System.out.println("3. 使用 @KafkaListener 注解监听消息");
        System.out.println("4. 享受自动重试、死信队列、审计日志等企业级功能");
        System.out.println("=============================\n");
    }

    /** 示例：自定义消息处理器 展示如何使用Kafka Starter的高级功能 */
    @Bean
    public MessageProcessor messageProcessor(AiKafkaTemplate aiKafkaTemplate) {

        return new MessageProcessor(aiKafkaTemplate);
    }
}

/** 消息处理器示例 */
class MessageProcessor {

    private final AiKafkaTemplate aiKafkaTemplate;

    public MessageProcessor(AiKafkaTemplate aiKafkaTemplate) {

        this.aiKafkaTemplate = aiKafkaTemplate;
    }

    /** 处理业务消息 */
    public void processBusinessMessage(String topic, String key, Object payload) {
        // 使用增强的KafkaTemplate发送消息
        aiKafkaTemplate
                .sendAsync(topic, key, payload)
                .whenComplete(
                        (result, throwable) -> {
                            if (throwable != null) {
                                System.err.println("消息发送失败: " + throwable.getMessage());
                            } else {
                                System.out.println(
                                        "消息发送成功: "
                                                + result.getRecordMetadata().topic()
                                                + ":"
                                                + result.getRecordMetadata().partition()
                                                + "@"
                                                + result.getRecordMetadata().offset());
                            }
                        });
    }

    /** 发送带自定义Headers的消息 */
    public void processMessageWithHeaders(String topic, String key, Object payload) {

        java.util.Map<String, String> customHeaders = new java.util.HashMap<>();
        customHeaders.put("message-type", "business-event");
        customHeaders.put("source-service", "demo-service");
        customHeaders.put("timestamp", String.valueOf(System.currentTimeMillis()));

        aiKafkaTemplate
                .sendAsync(topic, key, payload, customHeaders)
                .whenComplete(
                        (result, throwable) -> {
                            if (throwable != null) {
                                System.err.println("带Headers消息发送失败: " + throwable.getMessage());
                            } else {
                                System.out.println("带Headers消息发送成功: " + result.getRecordMetadata());
                            }
                        });
    }
}
