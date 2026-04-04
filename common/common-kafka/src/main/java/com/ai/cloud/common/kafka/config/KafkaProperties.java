package com.ai.cloud.common.kafka.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Kafka配置属性 提供Kafka相关配置的属性绑定
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@ConfigurationProperties(prefix = "ai.cloud.kafka")
public class KafkaProperties {

    /** 是否启用Kafka自动配置 */
    private boolean enabled = false;

    /** Kafka集群地址 */
    private String bootstrapServers = "localhost:9092";

    /** 生产者配置 */
    private ProducerProperties producer = new ProducerProperties();

    /** 消费者配置 */
    private ConsumerProperties consumer = new ConsumerProperties();

    /** 监听器配置 */
    private ListenerProperties listener = new ListenerProperties();

    /** 重试配置 */
    private RetryProperties retry = new RetryProperties();

    /** 死信队列配置 */
    private DlqProperties dlq = new DlqProperties();

    /** Topic配置 */
    private TopicProperties topic = new TopicProperties();

    /** 审计日志配置 */
    private AuditProperties audit = new AuditProperties();

    /** 指标采集配置 */
    private MetricsProperties metrics = new MetricsProperties();

    // Getters and Setters
    public boolean isEnabled() {

        return enabled;
    }

    public void setEnabled(boolean enabled) {

        this.enabled = enabled;
    }

    public String getBootstrapServers() {

        return bootstrapServers;
    }

    public void setBootstrapServers(String bootstrapServers) {

        this.bootstrapServers = bootstrapServers;
    }

    public ProducerProperties getProducer() {

        return producer;
    }

    public void setProducer(ProducerProperties producer) {

        this.producer = producer;
    }

    public ConsumerProperties getConsumer() {

        return consumer;
    }

    public void setConsumer(ConsumerProperties consumer) {

        this.consumer = consumer;
    }

    public ListenerProperties getListener() {

        return listener;
    }

    public void setListener(ListenerProperties listener) {

        this.listener = listener;
    }

    public RetryProperties getRetry() {

        return retry;
    }

    public void setRetry(RetryProperties retry) {

        this.retry = retry;
    }

    public DlqProperties getDlq() {

        return dlq;
    }

    public void setDlq(DlqProperties dlq) {

        this.dlq = dlq;
    }

    public TopicProperties getTopic() {

        return topic;
    }

    public void setTopic(TopicProperties topic) {

        this.topic = topic;
    }

    public AuditProperties getAudit() {

        return audit;
    }

    public void setAudit(AuditProperties audit) {

        this.audit = audit;
    }

    public MetricsProperties getMetrics() {

        return metrics;
    }

    public void setMetrics(MetricsProperties metrics) {

        this.metrics = metrics;
    }

    /** 生产者配置属性 */
    public static class ProducerProperties {

        /** 确认机制: 0, 1, all */
        private String acks = "all";

        /** 重试次数 */
        private int retries = 3;

        /** 批次大小 (字节) */
        private int batchSize = 16384;

        /** 延迟发送 (毫秒) */
        private int lingerMs = 1;

        /** 缓冲区大小 (字节) */
        private long bufferMemory = 33554432L;

        /** 压缩类型: none, gzip, snappy, lz4, zstd */
        private String compressionType = "snappy";

        // Getters and Setters
        public String getAcks() {

            return acks;
        }

        public void setAcks(String acks) {

            this.acks = acks;
        }

        public int getRetries() {

            return retries;
        }

        public void setRetries(int retries) {

            this.retries = retries;
        }

        public int getBatchSize() {

            return batchSize;
        }

        public void setBatchSize(int batchSize) {

            this.batchSize = batchSize;
        }

        public int getLingerMs() {

            return lingerMs;
        }

        public void setLingerMs(int lingerMs) {

            this.lingerMs = lingerMs;
        }

        public long getBufferMemory() {

            return bufferMemory;
        }

        public void setBufferMemory(long bufferMemory) {

            this.bufferMemory = bufferMemory;
        }

        public String getCompressionType() {

            return compressionType;
        }

        public void setCompressionType(String compressionType) {

            this.compressionType = compressionType;
        }
    }

    /** 消费者配置属性 */
    public static class ConsumerProperties {

        /** 消费者组ID */
        private String groupId = "${spring.application.name}-group";

        /** 自动偏移量重置策略 */
        private String autoOffsetReset = "latest";

        /** 是否自动提交 */
        private boolean enableAutoCommit = false;

        /** 最大拉取记录数 */
        private int maxPollRecords = 500;

        /** 信任的包路径 */
        private String trustedPackages = "com.ai.cloud.*";

        /** 默认值类型 */
        private String defaultValueType = "com.ai.cloud.common.kafka.event.DomainEvent";

        // Getters and Setters
        public String getGroupId() {

            return groupId;
        }

        public void setGroupId(String groupId) {

            this.groupId = groupId;
        }

        public String getAutoOffsetReset() {

            return autoOffsetReset;
        }

        public void setAutoOffsetReset(String autoOffsetReset) {

            this.autoOffsetReset = autoOffsetReset;
        }

        public boolean isEnableAutoCommit() {

            return enableAutoCommit;
        }

        public void setEnableAutoCommit(boolean enableAutoCommit) {

            this.enableAutoCommit = enableAutoCommit;
        }

        public int getMaxPollRecords() {

            return maxPollRecords;
        }

        public void setMaxPollRecords(int maxPollRecords) {

            this.maxPollRecords = maxPollRecords;
        }

        public String getTrustedPackages() {

            return trustedPackages;
        }

        public void setTrustedPackages(String trustedPackages) {

            this.trustedPackages = trustedPackages;
        }

        public String getDefaultValueType() {

            return defaultValueType;
        }

        public void setDefaultValueType(String defaultValueType) {

            this.defaultValueType = defaultValueType;
        }
    }

    /** 监听器配置属性 */
    public static class ListenerProperties {

        /** 并发消费者数量 */
        private int concurrency = 3;

        /** 轮询超时时间 (毫秒) */
        private int pollTimeout = 1000;

        // Getters and Setters
        public int getConcurrency() {

            return concurrency;
        }

        public void setConcurrency(int concurrency) {

            this.concurrency = concurrency;
        }

        public int getPollTimeout() {

            return pollTimeout;
        }

        public void setPollTimeout(int pollTimeout) {

            this.pollTimeout = pollTimeout;
        }
    }

    /** 重试配置属性 */
    public static class RetryProperties {

        /** 是否启用重试 */
        private boolean enabled = true;

        /** 最大重试次数 */
        private int maxAttempts = 3;

        /** 初始间隔 (毫秒) */
        private long initialInterval = 1000L;

        /** 最大间隔 (毫秒) */
        private long maxInterval = 10000L;

        /** 间隔倍数 */
        private double multiplier = 2.0;

        // Getters and Setters
        public boolean isEnabled() {

            return enabled;
        }

        public void setEnabled(boolean enabled) {

            this.enabled = enabled;
        }

        public int getMaxAttempts() {

            return maxAttempts;
        }

        public void setMaxAttempts(int maxAttempts) {

            this.maxAttempts = maxAttempts;
        }

        public long getInitialInterval() {

            return initialInterval;
        }

        public void setInitialInterval(long initialInterval) {

            this.initialInterval = initialInterval;
        }

        public long getMaxInterval() {

            return maxInterval;
        }

        public void setMaxInterval(long maxInterval) {

            this.maxInterval = maxInterval;
        }

        public double getMultiplier() {

            return multiplier;
        }

        public void setMultiplier(double multiplier) {

            this.multiplier = multiplier;
        }
    }

    /** 死信队列配置属性 */
    public static class DlqProperties {

        /** 是否启用死信队列 */
        private boolean enabled = true;

        /** 死信队列Topic后缀 */
        private String suffix = ".DLQ";

        /** 进入死信队列前的最大重试次数 */
        private int maxRetryBeforeDlq = 3;

        // Getters and Setters
        public boolean isEnabled() {

            return enabled;
        }

        public void setEnabled(boolean enabled) {

            this.enabled = enabled;
        }

        public String getSuffix() {

            return suffix;
        }

        public void setSuffix(String suffix) {

            this.suffix = suffix;
        }

        public int getMaxRetryBeforeDlq() {

            return maxRetryBeforeDlq;
        }

        public void setMaxRetryBeforeDlq(int maxRetryBeforeDlq) {

            this.maxRetryBeforeDlq = maxRetryBeforeDlq;
        }
    }

    /** Topic配置属性 */
    public static class TopicProperties {

        /** 是否自动创建Topic */
        private boolean autoCreate = true;

        /** 默认分区数 */
        private int defaultPartitions = 3;

        /** 默认副本因子 */
        private int defaultReplicationFactor = 1;

        // Getters and Setters
        public boolean isAutoCreate() {

            return autoCreate;
        }

        public void setAutoCreate(boolean autoCreate) {

            this.autoCreate = autoCreate;
        }

        public int getDefaultPartitions() {

            return defaultPartitions;
        }

        public void setDefaultPartitions(int defaultPartitions) {

            this.defaultPartitions = defaultPartitions;
        }

        public int getDefaultReplicationFactor() {

            return defaultReplicationFactor;
        }

        public void setDefaultReplicationFactor(int defaultReplicationFactor) {

            this.defaultReplicationFactor = defaultReplicationFactor;
        }
    }

    /** 审计日志配置属性 */
    public static class AuditProperties {

        /** 是否启用审计日志 */
        private boolean enabled = true;

        /** 审计日志Topic */
        private String logTopic = "kafka-audit";

        // Getters and Setters
        public boolean isEnabled() {

            return enabled;
        }

        public void setEnabled(boolean enabled) {

            this.enabled = enabled;
        }

        public String getLogTopic() {

            return logTopic;
        }

        public void setLogTopic(String logTopic) {

            this.logTopic = logTopic;
        }
    }

    /** 指标采集配置属性 */
    public static class MetricsProperties {

        /** 是否启用指标采集 */
        private boolean enabled = true;

        /** 导出间隔 (秒) */
        private int exportInterval = 60;

        // Getters and Setters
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
    }
}
