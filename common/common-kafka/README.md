# ai-cloud-plus Kafka Starter 使用指南

## 1. 添加依赖

在需要使用 Kafka 的微服务模块的 `pom.xml` 中添加依赖：

```xml
<dependency>
    <groupId>com.ai.cloud</groupId>
    <artifactId>common-kafka</artifactId>
    <version>1.0.0-SNAPSHOT</version>
</dependency>
```

## 2. 配置 application.yml

```yaml
ai:
  cloud:
    kafka:
      enabled: true
      bootstrap-servers: localhost:9092

      producer:
        acks: all
        retries: 3
        batch-size: 16384
        linger-ms: 1
        buffer-memory: 33554432
        compression-type: snappy

      consumer:
        group-id: ${spring.application.name}-group
        auto-offset-reset: latest
        enable-auto-commit: false
        max-poll-records: 500
        trusted-packages: com.ai.cloud.*
        default-value-type: com.ai.cloud.common.kafka.event.DomainEvent

      listener:
        concurrency: 3

      retry:
        enabled: true
        max-attempts: 3
        initial-interval: 1000
        max-interval: 10000
        multiplier: 2.0

      dlq:
        enabled: true
        suffix: .DLQ
        max-retry-before-dlq: 3

      topic:
        auto-create: true
        default-partitions: 3
        default-replication-factor: 1

      audit:
        enabled: true
        log-topic: kafka-audit

      metrics:
        enabled: true
        export-interval: 60
```

## 3. 发送消息示例

```java
@Service
public class MessageService {

    @Autowired
    private AiKafkaTemplate aiKafkaTemplate;

    public void sendMessage() {
        // 异步发送
        aiKafkaTemplate.sendAsync("test-topic", "key1", "Hello World!")
            .whenComplete((result, throwable) -> {
                if (throwable != null) {
                    log.error("发送失败", throwable);
                } else {
                    log.info("发送成功: {}", result.getRecordMetadata());
                }
            });

        // 同步发送
        SendResult<String, Object> syncResult = aiKafkaTemplate.sendSync(
            "sync-topic", "sync-key", "Sync message");

        // 批量发送
        List<KafkaMessage<String, Object>> messages = Arrays.asList(
            KafkaMessage.of("key1", "Message 1"),
            KafkaMessage.of("key2", "Message 2")
        );
        BatchSendResult batchResult = aiKafkaTemplate.sendBatch("batch-topic", messages);
    }
}
```

## 4. 发布事件示例

```java
@Service
public class UserService {

    @Autowired
    private KafkaEventBus kafkaEventBus;

    public void createUser(User user) {
        UserCreatedEvent event = new UserCreatedEvent();
        event.setUserId(user.getId());
        event.setUsername(user.getUsername());
        event.setEmail(user.getEmail());

        kafkaEventBus.publish(event);
    }
}
```

## 5. 消费消息示例

```java
@Component
public class MessageConsumer {

    @KafkaListener(topics = "test-topic", groupId = "my-group")
    public void handleMessage(String message, Acknowledgment acknowledgment) {
        try {
            // 处理业务逻辑
            processMessage(message);
            acknowledgment.acknowledge();
        } catch (Exception e) {
            log.error("处理消息失败", e);
            throw e; // 触发重试机制
        }
    }
}
```

## 6. 高级特性

### 消息头管理

```java
Map<String, String> customHeaders = new HashMap<>();
customHeaders.put("custom-header", "value");
customHeaders.put("business-key", "business-value");

aiKafkaTemplate.sendAsync("topic", "key", payload, customHeaders);
```

### 重试机制

```java
// 配置已在 application.yml 中启用
// 发送失败时会自动重试，达到最大重试次数后进入死信队列
```

### 死信队列

```java
// 当消息重试达到最大次数后，会被发送到死信队列
// 死信队列 Topic 名称为: 原Topic.DLQ
```

### 指标采集

```java
// 集成了 Micrometer 指标采集
// 可通过 /actuator/metrics endpoint 查看
```

## 7. 注意事项

1. **确保 Kafka 服务启动** - 在使用前确保 Kafka 集群可用
2. **Topic 自动创建** - 配置中启用了自动创建 Topic
3. **消费者组配置** - 为不同环境使用不同的消费者组ID
4. **异常处理** - 消费者中适当处理异常以触发重试机制
5. **性能调优** - 根据实际情况调整生产者和消费者的参数
