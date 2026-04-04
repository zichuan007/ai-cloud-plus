package com.ai.cloud.common.kafka.audit;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;

import com.ai.cloud.common.kafka.config.KafkaProperties;
import com.ai.cloud.common.kafka.event.DomainEvent;

/**
 * Kafka审计日志记录器
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
public class KafkaAuditLogger {

    private static final Logger logger = LoggerFactory.getLogger(KafkaAuditLogger.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final KafkaProperties kafkaProperties;
    private final boolean enabled;

    public KafkaAuditLogger(
            KafkaTemplate<String, Object> kafkaTemplate, KafkaProperties kafkaProperties) {
        this.kafkaTemplate = kafkaTemplate;
        this.kafkaProperties = kafkaProperties;
        this.enabled = kafkaProperties.getAudit().isEnabled();
    }

    /** 记录消息发送审计日志 */
    public void logMessageSent(
            String topic, String key, Object payload, Map<String, String> headers) {
        if (!enabled) {
            return;
        }

        AuditEvent auditEvent = new AuditEvent();
        auditEvent.setOperationType("MESSAGE_SENT");
        auditEvent.setOperationName("Kafka Send");
        auditEvent.setTargetService(topic);
        auditEvent.setRequestData(payload);
        auditEvent.setStartTime(System.currentTimeMillis());
        auditEvent.setEndTime(System.currentTimeMillis());
        auditEvent.setDurationMs(0);
        auditEvent.setSuccess(true);

        recordAudit(auditEvent);
    }

    /** 记录消息接收审计日志 */
    public void logMessageReceived(
            String topic, String key, Object payload, Map<String, String> headers) {
        if (!enabled) {
            return;
        }

        AuditEvent auditEvent = new AuditEvent();
        auditEvent.setOperationType("MESSAGE_RECEIVED");
        auditEvent.setOperationName("Kafka Receive");
        auditEvent.setSourceService(topic);
        auditEvent.setRequestData(payload);
        auditEvent.setStartTime(System.currentTimeMillis());
        auditEvent.setEndTime(System.currentTimeMillis());
        auditEvent.setDurationMs(0);
        auditEvent.setSuccess(true);

        recordAudit(auditEvent);
    }

    /** 记录事件发布审计日志 */
    public void logEventPublished(DomainEvent event) {
        if (!enabled) {
            return;
        }

        AuditEvent auditEvent = new AuditEvent();
        auditEvent.setOperationType("EVENT_PUBLISHED");
        auditEvent.setOperationName("Event Publish");
        auditEvent.setSourceService(event.getSourceService());
        auditEvent.setTargetService(getTopicFromEventType(event.getClass().getSimpleName()));
        auditEvent.setRequestData(event);
        auditEvent.setStartTime(System.currentTimeMillis());
        auditEvent.setEndTime(System.currentTimeMillis());
        auditEvent.setDurationMs(0);
        auditEvent.setSuccess(true);

        recordAudit(auditEvent);
    }

    /** 记录事件消费审计日志 */
    public void logEventConsumed(DomainEvent event) {
        if (!enabled) {
            return;
        }

        AuditEvent auditEvent = new AuditEvent();
        auditEvent.setOperationType("EVENT_CONSUMED");
        auditEvent.setOperationName("Event Consume");
        auditEvent.setSourceService(getTopicFromEventType(event.getClass().getSimpleName()));
        auditEvent.setTargetService(event.getSourceService());
        auditEvent.setRequestData(event);
        auditEvent.setStartTime(System.currentTimeMillis());
        auditEvent.setEndTime(System.currentTimeMillis());
        auditEvent.setDurationMs(0);
        auditEvent.setSuccess(true);

        recordAudit(auditEvent);
    }

    /** 记录异常审计日志 */
    public void logException(String operation, String description, Throwable throwable) {
        if (!enabled) {
            return;
        }

        AuditEvent auditEvent = new AuditEvent();
        auditEvent.setOperationType("EXCEPTION");
        auditEvent.setOperationName(operation);
        auditEvent.setErrorMessage(throwable.getMessage());
        auditEvent.setStartTime(System.currentTimeMillis());
        auditEvent.setEndTime(System.currentTimeMillis());
        auditEvent.setDurationMs(0);
        auditEvent.setSuccess(false);

        recordAudit(auditEvent);
    }

    /** 记录审计事件到Kafka */
    private void recordAudit(AuditEvent auditEvent) {
        try {
            String auditTopic = kafkaProperties.getAudit().getLogTopic();
            String key =
                    auditEvent.getAuditId() != null
                            ? auditEvent.getAuditId()
                            : java.util.UUID.randomUUID().toString();

            kafkaTemplate.send(auditTopic, key, auditEvent);
        } catch (Exception e) {
            // 如果记录审计日志失败，记录到应用日志中
            logger.error("Failed to record audit event: {}", auditEvent.getOperationName(), e);
        }
    }

    /** 从事件类型获取Topic名称 */
    private String getTopicFromEventType(String eventType) {
        // 将驼峰命名转换为小写并用连字符分隔
        return eventType.replaceAll("([a-z])([A-Z])", "$1-$2").toLowerCase();
    }
}
