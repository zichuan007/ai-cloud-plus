package com.ai.cloud.common.kafka.config;

import java.util.HashMap;
import java.util.Map;

import org.apache.kafka.clients.admin.AdminClientConfig;
import org.springframework.kafka.core.KafkaAdmin;

/**
 * Topic自动创建配置
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
public class KafkaTopicAutoCreator {

    private final KafkaProperties kafkaProperties;
    private final KafkaAdmin kafkaAdmin;

    public KafkaTopicAutoCreator(KafkaProperties kafkaProperties) {
        this.kafkaProperties = kafkaProperties;

        Map<String, Object> configs = new HashMap<>();
        configs.put(
                AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG, kafkaProperties.getBootstrapServers());
        this.kafkaAdmin = new KafkaAdmin(configs);
    }

    public KafkaAdmin getKafkaAdmin() {
        return kafkaAdmin;
    }

    public KafkaProperties getKafkaProperties() {
        return kafkaProperties;
    }
}
