package com.ai.cloud.demo.kafka;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

import com.ai.cloud.common.kafka.event.DomainEvent;

/**
 * Kafka消息消费者示例 展示如何接收和处理Kafka消息
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Component
public class KafkaMessageConsumer {

    /** 监听基础消息主题 */
    @KafkaListener(
            topics = "test-topic",
            groupId = "${spring.application.name}-test-group",
            containerFactory = "kafkaListenerContainerFactory")
    public void handleTestMessage(String message, Acknowledgment acknowledgment) {

        try {
            System.out.println("接收到消息: " + message);

            // 处理业务逻辑
            processMessage(message);

            // 手动确认消息
            acknowledgment.acknowledge();
        } catch (Exception e) {
            System.err.println("处理消息失败: " + e.getMessage());
            // 不确认消息，让其重试（根据配置）
            throw e;
        }
    }

    /** 监听带Header的消息主题 */
    @KafkaListener(
            topics = "demo-topic",
            groupId = "${spring.application.name}-demo-group",
            containerFactory = "kafkaListenerContainerFactory")
    public void handleDemoMessage(
            String message,
            org.springframework.messaging.MessageHeaders headers,
            Acknowledgment acknowledgment) {

        try {
            System.out.println("接收到带Headers的消息: " + message);

            // 从Headers中提取自定义信息
            String customHeader = headers.get("custom-header", String.class);
            String messageType = headers.get("message-type", String.class);

            System.out.println("自定义Header: " + customHeader);
            System.out.println("消息类型: " + messageType);

            // 处理业务逻辑
            processDemoMessage(message, customHeader, messageType);

            // 手动确认消息
            acknowledgment.acknowledge();
        } catch (Exception e) {
            System.err.println("处理Demo消息失败: " + e.getMessage());
            throw e;
        }
    }

    /** 监听事件主题 */
    @KafkaListener(
            topics = "user-created-event", // Topic名称根据事件类型自动转换
            groupId = "${spring.application.name}-event-group",
            containerFactory = "kafkaListenerContainerFactory")
    public void handleUserCreatedEvent(
            com.ai.cloud.demo.kafka.KafkaDemo.UserCreatedEvent event,
            org.springframework.messaging.MessageHeaders headers,
            Acknowledgment acknowledgment) {

        try {
            System.out.println("接收到用户创建事件: " + event.getEventId());
            System.out.println("用户ID: " + event.getUserId());
            System.out.println("用户名: " + event.getUsername());
            System.out.println("邮箱: " + event.getEmail());

            // 处理用户创建事件的业务逻辑
            handleUserCreation(event);

            // 手动确认消息
            acknowledgment.acknowledge();
        } catch (Exception e) {
            System.err.println("处理用户创建事件失败: " + e.getMessage());
            throw e;
        }
    }

    /** 通用事件处理器（处理所有DomainEvent类型的事件） */
    @KafkaListener(
            topics =
                    "#{'${ai.cloud.kafka.consumer.default-value-type}'.split('\\.')[0] +"
                            + " '-events'}",
            groupId = "${spring.application.name}-generic-event-group",
            containerFactory = "kafkaListenerContainerFactory")
    public void handleGenericEvent(
            DomainEvent event,
            org.springframework.messaging.MessageHeaders headers,
            Acknowledgment acknowledgment) {

        try {
            System.out.println("接收到通用事件: " + event.getEventType() + ", ID: " + event.getEventId());

            // 根据事件类型进行不同处理
            switch (event.getEventType()) {
                case "USER_CREATED":
                    // 处理用户创建事件
                    handleUserCreatedEvent(
                            (com.ai.cloud.demo.kafka.KafkaDemo.UserCreatedEvent) event,
                            headers,
                            acknowledgment);
                    break;
                    // 可以添加更多事件类型的处理
                default:
                    System.out.println("未处理的事件类型: " + event.getEventType());
                    acknowledgment.acknowledge();
                    break;
            }
        } catch (Exception e) {
            System.err.println("处理通用事件失败: " + e.getMessage());
            throw e;
        }
    }

    /** 处理基础消息 */
    private void processMessage(String message) {
        // 模拟业务处理
        System.out.println("处理消息: " + message);
    }

    /** 处理Demo消息 */
    private void processDemoMessage(String message, String customHeader, String messageType) {
        // 模拟业务处理
        System.out.println(
                "处理Demo消息: " + message + ", Header: " + customHeader + ", Type: " + messageType);
    }

    /** 处理用户创建事件 */
    private void handleUserCreation(com.ai.cloud.demo.kafka.KafkaDemo.UserCreatedEvent event) {
        // 模拟用户创建后的业务处理
        System.out.println("处理用户创建事件: " + event.getUsername() + "(" + event.getEmail() + ")");

        // 这里可以执行用户通知、初始化默认配置等操作
    }
}
