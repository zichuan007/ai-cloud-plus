package com.ai.cloud.common.kafka.metrics;

import java.util.concurrent.atomic.AtomicLong;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;

/**
 * Kafka指标采集器
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
public class KafkaMetricsCollector {

    private final MeterRegistry meterRegistry;
    private final AtomicLong totalMessagesSent = new AtomicLong(0);
    private final AtomicLong totalMessagesReceived = new AtomicLong(0);
    private final AtomicLong totalSendErrors = new AtomicLong(0);
    private final AtomicLong totalReceiveErrors = new AtomicLong(0);

    private Timer sendTimer;
    private Timer receiveTimer;
    private Counter sentCounter;
    private Counter receivedCounter;
    private Counter sendErrorCounter;
    private Counter receiveErrorCounter;

    public KafkaMetricsCollector(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
        initializeMetrics();
    }

    private void initializeMetrics() {
        // 初始化计数器
        sentCounter =
                Counter.builder("kafka.messages.sent.total")
                        .description("Total number of messages sent")
                        .register(meterRegistry);

        receivedCounter =
                Counter.builder("kafka.messages.received.total")
                        .description("Total number of messages received")
                        .register(meterRegistry);

        sendErrorCounter =
                Counter.builder("kafka.messages.send.errors.total")
                        .description("Total number of send errors")
                        .register(meterRegistry);

        receiveErrorCounter =
                Counter.builder("kafka.messages.receive.errors.total")
                        .description("Total number of receive errors")
                        .register(meterRegistry);

        // 初始化定时器
        sendTimer =
                Timer.builder("kafka.send.duration")
                        .description("Kafka send operation duration")
                        .register(meterRegistry);

        receiveTimer =
                Timer.builder("kafka.receive.duration")
                        .description("Kafka receive operation duration")
                        .register(meterRegistry);

        // 初始化Gauge
        Gauge.builder("kafka.messages.sent.total", totalMessagesSent, AtomicLong::get)
                .description("Total number of messages sent")
                .register(meterRegistry);

        Gauge.builder("kafka.messages.received.total", totalMessagesReceived, AtomicLong::get)
                .description("Total number of messages received")
                .register(meterRegistry);

        Gauge.builder("kafka.messages.send.errors.total", totalSendErrors, AtomicLong::get)
                .description("Total number of send errors")
                .register(meterRegistry);

        Gauge.builder("kafka.messages.receive.errors.total", totalReceiveErrors, AtomicLong::get)
                .description("Total number of receive errors")
                .register(meterRegistry);
    }

    /** 记录消息发送指标 */
    public void recordMessageSent(String topic, long durationMs) {
        totalMessagesSent.incrementAndGet();
        sentCounter.increment();
        sendTimer.record(durationMs, java.util.concurrent.TimeUnit.MILLISECONDS);
    }

    /** 记录消息接收指标 */
    public void recordMessageReceived(String topic) {
        totalMessagesReceived.incrementAndGet();
        receivedCounter.increment();
    }

    /** 记录发送错误指标 */
    public void recordSendError(String topic) {
        totalSendErrors.incrementAndGet();
        sendErrorCounter.increment();
    }

    /** 记录接收错误指标 */
    public void recordReceiveError(String topic) {
        totalReceiveErrors.incrementAndGet();
        receiveErrorCounter.increment();
    }

    /** 开始记录发送耗时 */
    public Timer.Sample startSendTimer() {
        return Timer.start(meterRegistry);
    }

    /** 结束记录发送耗时 */
    public void stopSendTimer(Timer.Sample sample, String topic) {
        if (sample != null) {
            sample.stop(sendTimer);
        }
    }

    /** 获取发送总数 */
    public long getTotalMessagesSent() {
        return totalMessagesSent.get();
    }

    /** 获取接收总数 */
    public long getTotalMessagesReceived() {
        return totalMessagesReceived.get();
    }

    /** 获取发送错误数 */
    public long getTotalSendErrors() {
        return totalSendErrors.get();
    }

    /** 获取接收错误数 */
    public long getTotalReceiveErrors() {
        return totalReceiveErrors.get();
    }
}
