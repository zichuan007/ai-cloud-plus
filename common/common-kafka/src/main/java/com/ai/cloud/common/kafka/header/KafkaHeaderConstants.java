package com.ai.cloud.common.kafka.header;

/**
 * Kafka消息Header常量定义 提供标准化的Header键名
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
public class KafkaHeaderConstants {

    /** 关联ID (分布式追踪) */
    public static final String CORRELATION_ID = "correlation-id";

    /** 消息ID */
    public static final String MESSAGE_ID = "message-id";

    /** 事件类型 */
    public static final String EVENT_TYPE = "event-type";

    /** 事件版本 */
    public static final String EVENT_VERSION = "event-version";

    /** 用户ID */
    public static final String USER_ID = "user-id";

    /** 用户名 */
    public static final String USER_NAME = "user-name";

    /** 租户ID */
    public static final String TENANT_ID = "tenant-id";

    /** 来源服务 */
    public static final String SOURCE_SERVICE = "source-service";

    /** 时间戳 */
    public static final String TIMESTAMP = "timestamp";

    /** 重试次数 */
    public static final String RETRY_COUNT = "retry-count";

    /** 死信队列原因 */
    public static final String DLQ_REASON = "dlq-reason";

    /** 消息创建时间 */
    public static final String CREATED_AT = "created-at";

    /** 消息过期时间 */
    public static final String EXPIRES_AT = "expires-at";

    /** 消息优先级 */
    public static final String PRIORITY = "priority";

    /** 消息标签 */
    public static final String TAGS = "tags";
}
