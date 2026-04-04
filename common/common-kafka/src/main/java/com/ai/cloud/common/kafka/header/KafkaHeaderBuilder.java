package com.ai.cloud.common.kafka.header;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.apache.kafka.common.header.Headers;
import org.apache.kafka.common.header.internals.RecordHeaders;

/**
 * Kafka消息Header构建器 提供统一的Header管理功能
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
public class KafkaHeaderBuilder {

    private final Map<String, byte[]> headers = new HashMap<>();

    /** 设置关联ID (用于分布式追踪) */
    public KafkaHeaderBuilder correlationId(String correlationId) {
        headers.put(KafkaHeaderConstants.CORRELATION_ID, correlationId.getBytes());
        return this;
    }

    /** 设置消息ID */
    public KafkaHeaderBuilder messageId(String messageId) {
        headers.put(KafkaHeaderConstants.MESSAGE_ID, messageId.getBytes());
        return this;
    }

    /** 设置事件类型 */
    public KafkaHeaderBuilder eventType(String eventType) {
        headers.put(KafkaHeaderConstants.EVENT_TYPE, eventType.getBytes());
        return this;
    }

    /** 设置事件版本 */
    public KafkaHeaderBuilder eventVersion(String version) {
        headers.put(KafkaHeaderConstants.EVENT_VERSION, version.getBytes());
        return this;
    }

    /** 设置用户ID */
    public KafkaHeaderBuilder userId(String userId) {
        headers.put(KafkaHeaderConstants.USER_ID, userId.getBytes());
        return this;
    }

    /** 设置用户名 */
    public KafkaHeaderBuilder userName(String userName) {
        headers.put(KafkaHeaderConstants.USER_NAME, userName.getBytes());
        return this;
    }

    /** 设置租户ID */
    public KafkaHeaderBuilder tenantId(String tenantId) {
        headers.put(KafkaHeaderConstants.TENANT_ID, tenantId.getBytes());
        return this;
    }

    /** 设置来源服务 */
    public KafkaHeaderBuilder sourceService(String sourceService) {
        headers.put(KafkaHeaderConstants.SOURCE_SERVICE, sourceService.getBytes());
        return this;
    }

    /** 设置时间戳 */
    public KafkaHeaderBuilder timestamp(long timestamp) {
        headers.put(KafkaHeaderConstants.TIMESTAMP, String.valueOf(timestamp).getBytes());
        return this;
    }

    /** 设置自定义Header */
    public KafkaHeaderBuilder custom(String key, String value) {
        headers.put(key, value.getBytes());
        return this;
    }

    /** 构建Headers对象 */
    public Headers build() {
        RecordHeaders recordHeaders = new RecordHeaders();
        headers.forEach(recordHeaders::add);
        return recordHeaders;
    }

    /** 获取所有Header */
    public Map<String, byte[]> getHeaders() {
        return new HashMap<>(headers);
    }

    /** 重置所有Header */
    public KafkaHeaderBuilder reset() {
        headers.clear();
        return this;
    }

    /** 创建新的构建器实例 */
    public static KafkaHeaderBuilder create() {
        return new KafkaHeaderBuilder();
    }

    /** 生成新的关联ID */
    public static String generateCorrelationId() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    /** 生成新的消息ID */
    public static String generateMessageId() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
