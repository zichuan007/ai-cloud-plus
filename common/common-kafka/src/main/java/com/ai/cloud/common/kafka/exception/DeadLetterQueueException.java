package com.ai.cloud.common.kafka.exception;

/**
 * 死信队列异常
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
public class DeadLetterQueueException extends RuntimeException {

    private final String originalTopic;
    private final String dlqTopic;
    private final Object message;

    public DeadLetterQueueException(
            String originalTopic, String dlqTopic, Object message, Throwable cause) {
        super(
                String.format(
                        "DLQ operation failed: originalTopic=%s, dlqTopic=%s, message=%s",
                        originalTopic, dlqTopic, message),
                cause);
        this.originalTopic = originalTopic;
        this.dlqTopic = dlqTopic;
        this.message = message;
    }

    public String getOriginalTopic() {
        return originalTopic;
    }

    public String getDlqTopic() {
        return dlqTopic;
    }

    public Object getMessageObject() {
        return message;
    }
}
