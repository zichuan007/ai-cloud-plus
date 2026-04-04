package com.ai.cloud.common.kafka.config;

import com.ai.cloud.common.kafka.audit.KafkaAuditLogger;
import com.ai.cloud.common.kafka.metrics.KafkaMetricsCollector;

/**
 * 指标配置类
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
public class KafkaMetricsConfig {

    private final KafkaMetricsCollector metricsCollector;
    private final KafkaAuditLogger auditLogger;

    public KafkaMetricsConfig(
            KafkaMetricsCollector metricsCollector, KafkaAuditLogger auditLogger) {
        this.metricsCollector = metricsCollector;
        this.auditLogger = auditLogger;
    }

    public KafkaMetricsCollector getMetricsCollector() {
        return metricsCollector;
    }

    public KafkaAuditLogger getAuditLogger() {
        return auditLogger;
    }
}
