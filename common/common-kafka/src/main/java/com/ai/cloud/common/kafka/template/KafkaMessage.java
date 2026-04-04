package com.ai.cloud.common.kafka.template;

/**
 * Kafka消息包装类
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
public class KafkaMessage<K, V> {

    private K key;
    private V payload;
    private String topic;
    private Integer partition;
    private Long timestamp;

    public KafkaMessage() {}

    public KafkaMessage(K key, V payload) {
        this.key = key;
        this.payload = payload;
    }

    public KafkaMessage(K key, V payload, String topic) {
        this.key = key;
        this.payload = payload;
        this.topic = topic;
    }

    public KafkaMessage(K key, V payload, String topic, Integer partition) {
        this.key = key;
        this.payload = payload;
        this.topic = topic;
        this.partition = partition;
    }

    public static <K, V> KafkaMessage<K, V> of(K key, V payload) {
        return new KafkaMessage<>(key, payload);
    }

    public static <K, V> KafkaMessage<K, V> of(K key, V payload, String topic) {
        return new KafkaMessage<>(key, payload, topic);
    }

    public static <K, V> KafkaMessage<K, V> of(K key, V payload, String topic, Integer partition) {
        return new KafkaMessage<>(key, payload, topic, partition);
    }

    // Getters and Setters
    public K getKey() {
        return key;
    }

    public void setKey(K key) {
        this.key = key;
    }

    public V getPayload() {
        return payload;
    }

    public void setPayload(V payload) {
        this.payload = payload;
    }

    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public Integer getPartition() {
        return partition;
    }

    public void setPartition(Integer partition) {
        this.partition = partition;
    }

    public Long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Long timestamp) {
        this.timestamp = timestamp;
    }
}
