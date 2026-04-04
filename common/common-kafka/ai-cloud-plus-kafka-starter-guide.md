# ai-cloud-plus Kafka Starter 使用指南

基于前面创建的 Kafka Learning Manual，这里专门介绍如何在 ai-cloud-plus 项目中使用我们开发的 Kafka Starter。

## 目录

1. [Starter 概述](#1-starter-概述)
2. [快速开始](#2-快速开始)
3. [配置详解](#3-配置详解)
4. [生产者使用](#4-生产者使用)
5. [消费者使用](#5-消费者使用)
6. [事件总线](#6-事件总线)
7. [高级特性](#7-高级特性)
8. [监控与运维](#8-监控与运维)

---

## 1. Starter 概述

### 1.1 项目结构

```
common-kafka/
├── config/           # 自动配置类
├── template/         # AiKafkaTemplate 封装
├── event/            # 事件总线相关
├── header/           # 消息头管理
├── audit/            # 审计日志
├── metrics/          # 指标采集
├── retry/            # 重试机制
├── dlq/              # 死信队列
└── demo/             # 使用示例
```

### 1.2 核心功能

- **AiKafkaTemplate**: 增强型 Kafka 模板，提供异步/同步发送、批量发送
- **KafkaEventBus**: 事件总线，支持领域事件发布/订阅
- **自动配置**: Spring Boot 自动配置，开箱即用
- **重试机制**: 基于 Spring Retry 的智能重试
- **死信队列**: 失败消息处理机制
- **审计日志**: 完整的消息审计追踪
- **指标采集**: Micrometer 指标集成

## 2. 快速开始

### 2.1 添加依赖

在需要使用 Kafka 功能的微服务模块的 `pom.xml` 中添加：

```xml
<dependency>
    <groupId>com.ai.cloud</groupId>
    <artifactId>common-kafka</artifactId>
    <version>1.0.0-SNAPSHOT</version>
</dependency>
```

### 2.2 配置 application.yml

```yaml
ai:
  cloud:
    kafka:
      enabled: true # 启用 Kafka 自动配置
      bootstrap-servers: localhost:9092 # Kafka 服务器地址

      producer:
        acks: all
        retries: 3
        batch-size: 16384
        linger-ms: 1

      consumer:
        group-id: ${spring.application.name}-group
        auto-offset-reset: earliest
        max-poll-records: 100

      # 启用重试和死信队列
      retry:
        enabled: true
        max-attempts: 3

      dlq:
        enabled: true
        suffix: .DLQ
```

### 2.3 基础使用

#### 发送消息

```java
@RestController
public class MessageController {

    @Autowired
    private AiKafkaTemplate aiKafkaTemplate;

    @PostMapping("/send-message")
    public ResponseEntity<String> sendMessage(@RequestParam String message) {
        // 异步发送
        aiKafkaTemplate.sendAsync("test-topic", "key1", message)
            .whenComplete((result, throwable) -> {
                if (throwable != null) {
                    log.error("消息发送失败", throwable);
                } else {
                    log.info("消息发送成功: {}", result.getRecordMetadata());
                }
            });

        return ResponseEntity.ok("消息已发送");
    }
}
```

## 3. 配置详解

### 3.1 全局配置参数

```yaml
ai:
  cloud:
    kafka:
      enabled: true # 是否启用自动配置
      bootstrap-servers: localhost:9092 # Kafka 服务器地址

      # 生产者配置
      producer:
        acks: all # 确认机制
        retries: 3 # 重试次数
        batch-size: 16384 # 批次大小
        linger-ms: 1 # 延迟发送时间
        buffer-memory: 33554432 # 缓冲区大小
        compression-type: snappy # 压缩类型

      # 消费者配置
      consumer:
        group-id: ${spring.application.name}-group # 消费者组
        auto-offset-reset: earliest # 偏移量重置策略
        enable-auto-commit: false # 禁用自动提交
        max-poll-records: 100 # 单次拉取最大记录数
        max-poll-interval-ms: 300000 # 最大拉取间隔（5分钟）

      # 监听器配置
      listener:
        concurrency: 3 # 并发消费者数量
        poll-timeout: 1000 # 轮询超时时间

      # 重试配置
      retry:
        enabled: true # 启用重试
        max-attempts: 3 # 最大重试次数
        initial-interval: 1000 # 初始间隔 ms
        max-interval: 10000 # 最大间隔 ms
        multiplier: 2.0 # 间隔倍数

      # 死信队列配置
      dlq:
        enabled: true # 启用死信队列
        suffix: .DLQ # 死信队列 Topic 后缀
        max-retry-before-dlq: 3 # 进入死信队列前的最大重试次数

      # Topic 配置
      topic:
        auto-create: true # 自动创建 Topic
        default-partitions: 3 # 默认分区数
        default-replication-factor: 1 # 默认副本因子

      # 审计日志配置
      audit:
        enabled: true # 启用审计
        log-topic: kafka-audit # 审计日志 Topic

      # 指标配置
      metrics:
        enabled: true # 启用指标采集
        export-interval: 60 # 导出间隔（秒）
```

### 3.2 环境隔离配置

不同环境使用不同的配置：

**application-dev.yml**

```yaml
ai:
  cloud:
    kafka:
      bootstrap-servers: dev-kafka:9092
      consumer:
        group-id: ${spring.application.name}-dev-group
```

**application-prod.yml**

```yaml
ai:
  cloud:
    kafka:
      bootstrap-servers: prod-kafka:9092
      consumer:
        group-id: ${spring.application.name}-prod-group
      retry:
        max-attempts: 5
      dlq:
        enabled: true
```

## 4. 生产者使用

### 4.1 基础发送

```java
@Service
public class MessageProducerService {

    @Autowired
    private AiKafkaTemplate aiKafkaTemplate;

    /**
     * 异步发送简单消息
     */
    public void sendSimpleMessage(String topic, String key, String message) {
        aiKafkaTemplate.sendAsync(topic, key, message)
            .whenComplete((result, throwable) -> {
                if (throwable != null) {
                    log.error("发送失败: {}", throwable.getMessage());
                } else {
                    log.info("发送成功: {}", result.getRecordMetadata());
                }
            });
    }

    /**
     * 同步发送消息
     */
    public void sendSyncMessage(String topic, String key, String message) {
        try {
            SendResult<String, Object> result = aiKafkaTemplate.sendSync(topic, key, message);
            log.info("同步发送成功: {}", result.getRecordMetadata());
        } catch (Exception e) {
            log.error("同步发送失败", e);
        }
    }

    /**
     * 发送带自定义 Headers 的消息
     */
    public void sendMessageWithHeaders(String topic, String key, Object payload) {
        Map<String, String> headers = new HashMap<>();
        headers.put("business-type", "user-action");
        headers.put("source-service", "user-service");
        headers.put("timestamp", String.valueOf(System.currentTimeMillis()));

        aiKafkaTemplate.sendAsync(topic, key, payload, headers)
            .whenComplete((result, throwable) -> {
                if (throwable != null) {
                    log.error("带Headers发送失败: {}", throwable.getMessage());
                } else {
                    log.info("带Headers发送成功: {}", result.getRecordMetadata());
                }
            });
    }

    /**
     * 批量发送消息
     */
    public void sendBatchMessage(String topic, List<MessageData> messages) {
        List<KafkaMessage<String, Object>> kafkaMessages = messages.stream()
            .map(msg -> KafkaMessage.of(msg.getKey(), msg.getPayload()))
            .collect(Collectors.toList());

        BatchSendResult result = aiKafkaTemplate.sendBatch(topic, kafkaMessages);

        // 等待所有发送完成
        result.waitForAll();

        log.info("批量发送完成 - 成功: {}, 失败: {}",
            result.getSuccessCount(), result.getFailureCount());
    }
}
```

### 4.2 颞强功能使用

```java
@Service
public class AdvancedMessagingService {

    @Autowired
    private AiKafkaTemplate aiKafkaTemplate;

    /**
     * 发送带关联ID的消息（用于分布式追踪）
     */
    public void sendTracedMessage(String topic, String key, Object payload) {
        String correlationId = KafkaHeaderBuilder.generateCorrelationId();

        aiKafkaTemplate.sendWithCorrelation(topic, key, payload, correlationId)
            .whenComplete((result, throwable) -> {
                if (throwable != null) {
                    log.error("关联消息发送失败: {}", throwable.getMessage());
                } else {
                    log.info("关联消息发送成功 [{}]: {}", correlationId, result.getRecordMetadata());
                }
            });
    }

    /**
     * 消息发送重试机制演示
     */
    public void sendWithRetry(String topic, String key, Object payload) {
        // 使用内置的重试机制
        // 如果发送失败，会自动重试，达到最大次数后进入死信队列
        aiKafkaTemplate.sendAsync(topic, key, payload)
            .whenComplete((result, throwable) -> {
                if (throwable != null) {
                    log.warn("消息发送经过重试后仍然失败: {}", throwable.getMessage());
                    // 这里可以记录到告警系统
                } else {
                    log.info("消息发送成功（可能经过了重试）: {}", result.getRecordMetadata());
                }
            });
    }
}
```

## 5. 消费者使用

### 5.1 基础消费者

```java
@Component
@Slf4j
public class BasicMessageConsumer {

    /**
     * 消费简单字符串消息
     */
    @KafkaListener(topics = "simple-messages", groupId = "basic-consumer-group")
    public void consumeSimpleMessage(String message, Acknowledgment acknowledgment) {
        try {
            log.info("接收到简单消息: {}", message);

            // 处理业务逻辑
            processSimpleMessage(message);

            // 手动确认消息
            acknowledgment.acknowledge();
        } catch (Exception e) {
            log.error("处理简单消息失败", e);
            // 不确认消息，让其重试
            throw e;
        }
    }

    /**
     * 消费带 Headers 的消息
     */
    @KafkaListener(topics = "messages-with-headers", groupId = "header-consumer-group")
    public void consumeMessageWithHeaders(
            String message,
            MessageHeaders headers,
            Acknowledgment acknowledgment) {
        try {
            log.info("接收到带Headers的消息: {}", message);

            // 提取自定义 Headers
            String businessType = headers.get("business-type", String.class);
            String sourceService = headers.get("source-service", String.class);
            String timestampStr = headers.get("timestamp", String.class);

            log.info("业务类型: {}, 来源服务: {}, 时间戳: {}",
                businessType, sourceService, timestampStr);

            // 处理业务逻辑
            processMessageWithHeaders(message, businessType, sourceService);

            // 确认消息
            acknowledgment.acknowledge();
        } catch (Exception e) {
            log.error("处理带Headers消息失败", e);
            throw e;
        }
    }

    /**
     * 消费 JSON 对象消息
     */
    @KafkaListener(topics = "json-messages", groupId = "json-consumer-group")
    public void consumeJsonMessage(
            JsonMessage jsonMessage,
            Acknowledgment acknowledgment) {
        try {
            log.info("接收到JSON消息: {}", jsonMessage);

            // 处理业务逻辑
            processJsonMessage(jsonMessage);

            // 确认消息
            acknowledgment.acknowledge();
        } catch (Exception e) {
            log.error("处理JSON消息失败", e);
            throw e;
        }
    }

    private void processSimpleMessage(String message) {
        // 业务处理逻辑
        log.info("处理简单消息: {}", message);
    }

    private void processMessageWithHeaders(String message, String businessType, String sourceService) {
        // 根据业务类型和源服务进行不同处理
        switch (businessType) {
            case "user-action":
                processUserAction(message, sourceService);
                break;
            case "system-event":
                processSystemEvent(message, sourceService);
                break;
            default:
                log.warn("未知的业务类型: {}", businessType);
        }
    }

    private void processJsonMessage(JsonMessage jsonMessage) {
        // JSON 消息处理逻辑
        log.info("处理JSON消息: {}", jsonMessage);
    }

    private void processUserAction(String message, String sourceService) {
        log.info("处理用户行为: {} from {}", message, sourceService);
    }

    private void processSystemEvent(String message, String sourceService) {
        log.info("处理系统事件: {} from {}", message, sourceService);
    }
}
```

### 5.2 高级消费者模式

```java
@Component
@Slf4j
public class AdvancedMessageConsumer {

    /**
     * 并发消费配置
     */
    @KafkaListener(
        topics = "high-throughput-topic",
        groupId = "high-throughput-group",
        concurrency = "5"  // 5个并发消费者
    )
    public void consumeHighThroughputMessage(String message, Acknowledgment acknowledgment) {
        try {
            log.debug("并行处理消息: {}", message.substring(0, Math.min(message.length(), 50)));

            // 快速处理逻辑
            processHighThroughputMessage(message);

            acknowledgment.acknowledge();
        } catch (Exception e) {
            log.error("并行处理消息失败", e);
            throw e;
        }
    }

    /**
     * 错误处理消费者
     */
    @KafkaListener(topics = "error-handling-topic", groupId = "error-handling-group")
    public void consumeWithDetailedErrorHandling(
            String message,
            Acknowledgment acknowledgment,
            ConsumerRecord<String, String> consumerRecord) {
        try {
            log.info("处理消息 (Partition: {}, Offset: {}): {}",
                consumerRecord.partition(),
                consumerRecord.offset(),
                message);

            // 模拟可能出现错误的业务逻辑
            processWithErrorHandling(message);

            acknowledgment.acknowledge();
        } catch (TransientException e) {
            // 临时性错误，让其重试
            log.warn("临时性错误，消息将重试: {}", e.getMessage());
            throw e;
        } catch (PermanentException e) {
            // 永久性错误，记录后确认（不重试）
            log.error("永久性错误，跳过消息: {}", e.getMessage());
            log.error("原始消息内容: {}", message);
            // 记录到错误日志或告警系统
            recordPermanentError(consumerRecord, e);
            acknowledgment.acknowledge();  // 确认消息，不再重试
        } catch (Exception e) {
            // 其他错误
            log.error("未知错误", e);
            throw e;
        }
    }

    /**
     * 死信队列消费者
     */
    @KafkaListener(topics = "high-throughput-topic.DLQ", groupId = "dlq-processor-group")
    public void consumeFromDeadLetterQueue(
            String message,
            MessageHeaders headers,
            Acknowledgment acknowledgment) {
        try {
            log.error("从死信队列接收到消息: {}", message);

            // 记录到错误日志
            String originalTopic = headers.get("original-topic", String.class);
            String dlqReason = headers.get("dlq-reason", String.class);

            log.error("原始Topic: {}, 死信原因: {}", originalTopic, dlqReason);

            // 这里可以发送告警或人工处理
            handleDeadLetterMessage(message, originalTopic, dlqReason);

            acknowledgment.acknowledge();
        } catch (Exception e) {
            log.error("处理死信队列消息失败", e);
            throw e;
        }
    }

    private void processHighThroughputMessage(String message) {
        // 快速处理逻辑
        log.trace("并行处理: {}", message);
    }

    private void processWithErrorHandling(String message) throws TransientException, PermanentException {
        // 模拟业务处理
        if (message.contains("transient-error")) {
            throw new TransientException("模拟临时性错误");
        } else if (message.contains("permanent-error")) {
            throw new PermanentException("模拟永久性错误");
        }

        // 正常处理
        log.info("正常处理消息: {}", message);
    }

    private void recordPermanentError(ConsumerRecord<String, String> record, Exception e) {
        // 记录永久性错误到日志或告警系统
        log.error("永久性错误记录 - Topic: {}, Partition: {}, Offset: {}, Error: {}",
            record.topic(), record.partition(), record.offset(), e.getMessage());
    }

    private void handleDeadLetterMessage(String message, String originalTopic, String reason) {
        // 处理死信队列消息
        log.error("死信队列消息处理 - 原始Topic: {}, 原因: {}, 消息: {}",
            originalTopic, reason, message);

        // 这里可以发送告警
        sendAlert(originalTopic, reason, message);
    }

    private void sendAlert(String originalTopic, String reason, String message) {
        // 发送告警逻辑
        log.warn("发送告警 - Topic: {}, Reason: {}", originalTopic, reason);
    }
}

// 自定义异常类
class TransientException extends Exception {
    public TransientException(String message) {
        super(message);
    }
}

class PermanentException extends Exception {
    public PermanentException(String message) {
        super(message);
    }
}
```

## 6. 事件总线

### 6.1 颞域事件定义

```java
/**
 * 用户创建事件
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class UserCreatedEvent extends DomainEvent {
    private String userId;
    private String username;
    private String email;
    private String phone;

    public UserCreatedEvent() {
        super();
        setEventType("USER_CREATED");
    }
}

/**
 * 订单创建事件
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class OrderCreatedEvent extends DomainEvent {
    private String orderId;
    private String userId;
    private BigDecimal amount;
    private String productIds;

    public OrderCreatedEvent() {
        super();
        setEventType("ORDER_CREATED");
    }
}

/**
 * 库存变更事件
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class InventoryChangedEvent extends DomainEvent {
    private String productId;
    private Integer quantity;
    private String operation; // INCREASE, DECREASE

    public InventoryChangedEvent() {
        super();
        setEventType("INVENTORY_CHANGED");
    }
}
```

### 6.2 事件发布

```java
@Service
@Slf4j
public class EventPublishingService {

    @Autowired
    private KafkaEventBus kafkaEventBus;

    /**
     * 发布用户创建事件
     */
    public void publishUserCreatedEvent(String userId, String username, String email) {
        UserCreatedEvent event = new UserCreatedEvent();
        event.setUserId(userId);
        event.setUsername(username);
        event.setEmail(email);
        event.setAggregateId(userId);
        event.setTenantId("default-tenant");

        kafkaEventBus.publish(event)
            .whenComplete((result, throwable) -> {
                if (throwable != null) {
                    log.error("用户创建事件发布失败", throwable);
                } else {
                    log.info("用户创建事件发布成功: {}", result.getRecordMetadata());
                }
            });
    }

    /**
     * 发布订单创建事件
     */
    public void publishOrderCreatedEvent(String orderId, String userId, BigDecimal amount, String productIds) {
        OrderCreatedEvent event = new OrderCreatedEvent();
        event.setOrderId(orderId);
        event.setUserId(userId);
        event.setAmount(amount);
        event.setProductIds(productIds);
        event.setAggregateId(orderId);
        event.setTenantId("default-tenant");

        kafkaEventBus.publish(event)
            .whenComplete((result, throwable) -> {
                if (throwable != null) {
                    log.error("订单创建事件发布失败", throwable);
                } else {
                    log.info("订单创建事件发布成功: {}", result.getRecordMetadata());
                }
            });
    }

    /**
     * 批量发布事件
     */
    public void publishMultipleEvents(List<DomainEvent> events) {
        BatchSendResult result = kafkaEventBus.publishBatch(events);

        result.waitForAll();

        log.info("批量事件发布完成 - 成功: {}, 失败: {}",
            result.getSuccessCount(), result.getFailureCount());
    }

    /**
     * 发送命令消息
     */
    public void sendNotificationCommand(String targetService, NotificationCommand command) {
        kafkaEventBus.sendCommand(targetService, command)
            .whenComplete((result, throwable) -> {
                if (throwable != null) {
                    log.error("通知命令发送失败", throwable);
                } else {
                    log.info("通知命令发送成功: {}", result.getRecordMetadata());
                }
            });
    }
}
```

### 6.3 事件消费

```java
@Component
@Slf4j
public class EventConsumingService {

    /**
     * 消费用户创建事件
     */
    @KafkaListener(topics = "user-created", groupId = "user-service-event-group")
    public void consumeUserCreatedEvent(UserCreatedEvent event, Acknowledgment acknowledgment) {
        try {
            log.info("接收到用户创建事件: {}", event);

            // 更新用户相关信息
            updateUserProfile(event);

            // 发送欢迎邮件
            sendWelcomeEmail(event);

            acknowledgment.acknowledge();
        } catch (Exception e) {
            log.error("处理用户创建事件失败", e);
            throw e;
        }
    }

    /**
     * 消费订单创建事件
     */
    @KafkaListener(topics = "order-created", groupId = "inventory-service-event-group")
    public void consumeOrderCreatedEvent(OrderCreatedEvent event, Acknowledgment acknowledgment) {
        try {
            log.info("接收到订单创建事件: {}", event);

            // 更新库存
            updateInventory(event.getProductIds());

            // 记录订单日志
            logOrderEvent(event);

            acknowledgment.acknowledge();
        } catch (Exception e) {
            log.error("处理订单创建事件失败", e);
            throw e;
        }
    }

    /**
     * 通用事件处理器
     */
    @KafkaListener(topics = "domain-events", groupId = "general-event-handler-group")
    public void consumeDomainEvent(DomainEvent event, Acknowledgment acknowledgment) {
        try {
            log.info("接收到通用事件 [{}]: {}", event.getEventType(), event.getEventId());

            switch (event.getEventType()) {
                case "USER_CREATED":
                    handleUserCreated((UserCreatedEvent) event);
                    break;
                case "ORDER_CREATED":
                    handleOrderCreated((OrderCreatedEvent) event);
                    break;
                case "INVENTORY_CHANGED":
                    handleInventoryChanged((InventoryChangedEvent) event);
                    break;
                default:
                    log.warn("未处理的事件类型: {}", event.getEventType());
                    break;
            }

            acknowledgment.acknowledge();
        } catch (Exception e) {
            log.error("处理通用事件失败", e);
            throw e;
        }
    }

    private void updateUserProfile(UserCreatedEvent event) {
        log.info("更新用户档案: {}", event.getUsername());
        // 更新用户档案逻辑
    }

    private void sendWelcomeEmail(UserCreatedEvent event) {
        log.info("发送欢迎邮件给: {}", event.getEmail());
        // 发送邮件逻辑
    }

    private void updateInventory(String productIds) {
        log.info("更新库存: {}", productIds);
        // 更新库存逻辑
    }

    private void logOrderEvent(OrderCreatedEvent event) {
        log.info("记录订单事件: {}", event.getOrderId());
        // 记录订单日志逻辑
    }

    private void handleUserCreated(UserCreatedEvent event) {
        log.info("处理用户创建: {}", event.getUsername());
    }

    private void handleOrderCreated(OrderCreatedEvent event) {
        log.info("处理订单创建: {}", event.getOrderId());
    }

    private void handleInventoryChanged(InventoryChangedEvent event) {
        log.info("处理库存变更: {} - {}", event.getProductId(), event.getQuantity());
    }
}
```

## 7. 高级特性

### 7.1 消息头管理

```java
@Service
public class HeaderManagementService {

    @Autowired
    private AiKafkaTemplate aiKafkaTemplate;

    /**
     * 使用统的消息头构建器
     */
    public void sendMessageWithStandardHeaders(String topic, String key, Object payload) {
        // 创建标准消息头
        var headers = KafkaHeaderBuilder.create()
            .messageId(KafkaHeaderBuilder.generateMessageId())
            .correlationId(KafkaHeaderBuilder.generateCorrelationId())
            .timestamp(System.currentTimeMillis())
            .sourceService("user-service")
            .userId("user123")
            .tenantId("tenant1")
            .build();

        ProducerRecord<String, Object> record = new ProducerRecord<>(topic, key, payload);
        record.headers(headers);

        aiKafkaTemplate.getKafkaTemplate().send(record);
    }

    /**
     * 消费消息并提取标准头信息
     */
    @KafkaListener(topics = "standard-headers-topic", groupId = "header-extractor-group")
    public void consumeWithStandardHeaders(
            String message,
            MessageHeaders headers,
            Acknowledgment acknowledgment) {
        try {
            // 提取标准头信息
            String messageId = headers.get(KafkaHeaderConstants.MESSAGE_ID, String.class);
            String correlationId = headers.get(KafkaHeaderConstants.CORRELATION_ID, String.class);
            String sourceService = headers.get(KafkaHeaderConstants.SOURCE_SERVICE, String.class);
            String userId = headers.get(KafkaHeaderConstants.USER_ID, String.class);
            String tenantId = headers.get(KafkaHeaderConstants.TENANT_ID, String.class);

            log.info("消息ID: {}, 关联ID: {}, 源服务: {}, 用户ID: {}, 租户ID: {}",
                messageId, correlationId, sourceService, userId, tenantId);

            // 业务处理逻辑
            processMessageWithContext(message, correlationId, userId, tenantId);

            acknowledgment.acknowledge();
        } catch (Exception e) {
            log.error("处理带标准头的消息失败", e);
            throw e;
        }
    }

    private void processMessageWithContext(String message, String correlationId, String userId, String tenantId) {
        // 带上下文信息的业务处理
        log.info("处理消息: {} (关联ID: {}, 用户: {}, 租户: {})", message, correlationId, userId, tenantId);
    }
}
```

### 7.2 指标与监控

```java
@RestController
@RequestMapping("/monitoring")
public class KafkaMonitoringController {

    @Autowired
    private KafkaMetricsConfig kafkaMetricsConfig;

    /**
     * 获取 Kafka 指标
     */
    @GetMapping("/metrics")
    public ResponseEntity<Map<String, Object>> getKafkaMetrics() {
        KafkaMetricsCollector collector = kafkaMetricsConfig.getMetricsCollector();

        Map<String, Object> metrics = new HashMap<>();
        metrics.put("totalMessagesSent", collector.getTotalMessagesSent());
        metrics.put("totalMessagesReceived", collector.getTotalMessagesReceived());
        metrics.put("totalSendErrors", collector.getTotalSendErrors());
        metrics.put("totalReceiveErrors", collector.getTotalReceiveErrors());

        return ResponseEntity.ok(metrics);
    }

    /**
     * 获取审计日志
     */
    @GetMapping("/audit")
    public ResponseEntity<List<AuditEvent>> getAuditEvents(
            @RequestParam(defaultValue = "10") int limit) {
        // 这里应该从审计日志 Topic 或存储中获取最近的审计事件
        // 为了示例，返回空列表
        return ResponseEntity.ok(Collections.emptyList());
    }
}
```

## 8. 监控与运维

### 8.1 偏常处理

```java
@Component
@Slf4j
public class KafkaExceptionHandler {

    /**
     * 全局 Kafka 异常处理
     */
    @EventListener
    public void handleKafkaException(Exception event) {
        if (event instanceof org.apache.kafka.common.errors.SerializationException ||
            event instanceof org.apache.kafka.common.errors.TimeoutException ||
            event instanceof org.apache.kafka.common.errors.NetworkException) {
            log.error("Kafka 相常: {}", event.getMessage(), event);

            // 发送告警
            sendKafkaAlert(event);
        }
    }

    /**
     * 发送 Kafka 相常告警
     */
    private void sendKafkaAlert(Exception exception) {
        // 发送告警到监控系统
        log.warn("Kafka 异常告警: {}", exception.getMessage());
    }
}
```

### 8.2 偏健性检查

```java
@Component
@Slf4j
public class KafkaHealthIndicator implements HealthIndicator {

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    @Override
    public Health health() {
        try {
            // 尝试发送一条测试消息
            String testTopic = "health-check-topic";
            String testMessage = "health-check-" + System.currentTimeMillis();

            SendResult<String, Object> result = kafkaTemplate.send(testTopic, "health", testMessage).get();

            if (result.getRecordMetadata() != null) {
                log.debug("Kafka 连键性检查通过");
                return Health.up()
                    .withDetail("status", "healthy")
                    .withDetail("topic", testTopic)
                    .withDetail("offset", result.getRecordMetadata().offset())
                    .build();
            } else {
                log.warn("Kafka 连键性检查失败 - 无法获取元数据");
                return Health.down()
                    .withDetail("status", "unhealthy")
                    .withDetail("error", "Cannot get metadata")
                    .build();
            }
        } catch (Exception e) {
            log.error("Kafka 连键性检查失败", e);
            return Health.down()
                .withDetail("status", "unhealthy")
                .withDetail("error", e.getMessage())
                .build();
        }
    }
}
```

### 8.3 配置热更新

```java
@Component
@Slf4j
public class KafkaConfigChangeListener {

    /**
     * 监听配置变更
     */
    @EventListener
    public void handleConfigChange(EnvironmentChangeEvent event) {
        if (event.getKeySet().stream().anyMatch(key -> key.startsWith("ai.cloud.kafka"))) {
            log.info("Kafka 配置发生变化，需要重启或重新配置");
            // 这里可以实现配置热更新逻辑
            handleConfigurationChange();
        }
    }

    private void handleConfigurationChange() {
        log.info("处理 Kafka 配置变更...");
        // 实现配置变更处理逻辑
    }
}
```

---

这个使用指南专门针对 ai-cloud-plus 项目中的 Kafka Starter，涵盖了从基础使用到高级特性的所有方面。建议按照以下顺序学习：

1. **快速开始**: 了解如何在项目中添加依赖和基本配置
2. **生产者使用**: 学习如何发送各种类型的消息
3. **消费者使用**: 学习如何消费和处理消息
4. **事件总线**: 了解领域驱动设计和事件驱动架构
5. **高级特性**: 学习指标监控、异常处理等企业级功能

通过这个指南，你可以全面掌握 ai-cloud-plus 项目中 Kafka Starter 的使用方法。
