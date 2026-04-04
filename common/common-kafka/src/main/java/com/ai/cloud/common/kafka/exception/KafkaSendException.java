package com.ai.cloud.common.kafka.exception;

/**
 * Kafka发送异常
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
public class KafkaSendException extends RuntimeException {

    private final String topic;
    private final String key;
    private final Object payload;

    public KafkaSendException(String topic, String key, Object payload, Throwable cause) {
        super(
                String.format(
                        "Kafka send failed: topic=%s, key=%s, payload=%s", topic, key, payload),
                cause);
        this.topic = topic;
        this.key = key;
        this.payload = payload;
    }

    public String getTopic() {
        return topic;
    }

    public String getKey() {
        return key;
    }

    public Object getPayload() {
        return payload;
    }
}
