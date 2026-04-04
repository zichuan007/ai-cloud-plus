package com.ai.cloud.common.kafka.template;

import com.ai.cloud.common.kafka.config.KafkaProperties;

/**
 * 重试模板实现
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
public class KafkaRetryTemplate {

    private final org.springframework.retry.support.RetryTemplate retryTemplate;

    public KafkaRetryTemplate(KafkaProperties.RetryProperties retryProperties) {
        if (!retryProperties.isEnabled()) {
            this.retryTemplate = null;
            return;
        }

        this.retryTemplate =
                org.springframework.retry.support.RetryTemplate.builder()
                        .maxAttempts(retryProperties.getMaxAttempts())
                        .exponentialBackoff(
                                retryProperties.getInitialInterval(),
                                retryProperties.getMultiplier(),
                                retryProperties.getMaxInterval())
                        .build();
    }

    /** 执行带重试的操作 */
    public <T> T execute(java.util.function.Supplier<T> operation) {
        if (retryTemplate == null) {
            return operation.get();
        }

        return retryTemplate.execute(context -> operation.get());
    }

    /** 执行带重试的操作（无返回值） */
    public void executeVoid(java.lang.Runnable operation) {
        if (retryTemplate == null) {
            operation.run();
            return;
        }

        retryTemplate.execute(
                context -> {
                    operation.run();
                    return null;
                });
    }

    public org.springframework.retry.support.RetryTemplate getRetryTemplate() {
        return retryTemplate;
    }
}
