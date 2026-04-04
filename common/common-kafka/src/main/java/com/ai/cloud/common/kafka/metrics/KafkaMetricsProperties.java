package com.ai.cloud.common.kafka.metrics;

/**
 * Kafka指标属性配置
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
public class KafkaMetricsProperties {

    /** 是否启用指标采集 */
    private boolean enabled = true;

    /** 指标导出间隔（秒） */
    private int exportInterval = 60;

    /** 是否启用JMX导出 */
    private boolean jmxEnabled = false;

    /** JMX域名 */
    private String jmxDomain = "com.ai.cloud.kafka";

    /** 是否启用Prometheus导出 */
    private boolean prometheusEnabled = true;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public int getExportInterval() {
        return exportInterval;
    }

    public void setExportInterval(int exportInterval) {
        this.exportInterval = exportInterval;
    }

    public boolean isJmxEnabled() {
        return jmxEnabled;
    }

    public void setJmxEnabled(boolean jmxEnabled) {
        this.jmxEnabled = jmxEnabled;
    }

    public String getJmxDomain() {
        return jmxDomain;
    }

    public void setJmxDomain(String jmxDomain) {
        this.jmxDomain = jmxDomain;
    }

    public boolean isPrometheusEnabled() {
        return prometheusEnabled;
    }

    public void setPrometheusEnabled(boolean prometheusEnabled) {
        this.prometheusEnabled = prometheusEnabled;
    }
}
