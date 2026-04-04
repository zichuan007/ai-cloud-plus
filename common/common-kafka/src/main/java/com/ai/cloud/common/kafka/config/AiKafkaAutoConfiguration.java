package com.ai.cloud.common.kafka.config;

import java.util.HashMap;
import java.util.Map;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.listener.ContainerProperties;
import org.springframework.kafka.support.serializer.ErrorHandlingDeserializer;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.kafka.support.serializer.JsonSerializer;

import com.ai.cloud.common.kafka.event.KafkaEventBus;
import com.ai.cloud.common.kafka.header.KafkaHeaderBuilder;
import com.ai.cloud.common.kafka.template.AiKafkaTemplate;

import lombok.RequiredArgsConstructor;

/**
 * Kafka自动配置类 提供KafkaTemplate封装和事件总线功能
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Configuration
@ConditionalOnClass(KafkaTemplate.class)
@ConditionalOnProperty(
        prefix = "ai.cloud.kafka",
        name = "enabled",
        havingValue = "true",
        matchIfMissing = false)
@EnableConfigurationProperties(KafkaProperties.class)
@RequiredArgsConstructor
public class AiKafkaAutoConfiguration {

    private final KafkaProperties kafkaProperties;

    /** 生产者配置 */
    private Map<String, Object> producerConfigs() {
        Map<String, Object> props = new HashMap<>();
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, kafkaProperties.getBootstrapServers());
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
        props.put(ProducerConfig.ACKS_CONFIG, kafkaProperties.getProducer().getAcks());
        props.put(ProducerConfig.RETRIES_CONFIG, kafkaProperties.getProducer().getRetries());
        props.put(ProducerConfig.BATCH_SIZE_CONFIG, kafkaProperties.getProducer().getBatchSize());
        props.put(ProducerConfig.LINGER_MS_CONFIG, kafkaProperties.getProducer().getLingerMs());
        props.put(
                ProducerConfig.BUFFER_MEMORY_CONFIG,
                kafkaProperties.getProducer().getBufferMemory());
        props.put(
                ProducerConfig.COMPRESSION_TYPE_CONFIG,
                kafkaProperties.getProducer().getCompressionType());
        return props;
    }

    /** 消费者配置 */
    private Map<String, Object> consumerConfigs() {
        Map<String, Object> props = new HashMap<>();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, kafkaProperties.getBootstrapServers());
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, ErrorHandlingDeserializer.class);
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, ErrorHandlingDeserializer.class);
        props.put(ErrorHandlingDeserializer.KEY_DESERIALIZER_CLASS, StringDeserializer.class);
        props.put(ErrorHandlingDeserializer.VALUE_DESERIALIZER_CLASS, JsonDeserializer.class);
        props.put(
                JsonDeserializer.TRUSTED_PACKAGES,
                kafkaProperties.getConsumer().getTrustedPackages());
        props.put(
                JsonDeserializer.VALUE_DEFAULT_TYPE,
                kafkaProperties.getConsumer().getDefaultValueType());
        props.put(
                ConsumerConfig.AUTO_OFFSET_RESET_CONFIG,
                kafkaProperties.getConsumer().getAutoOffsetReset());
        props.put(
                ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG,
                kafkaProperties.getConsumer().isEnableAutoCommit());
        props.put(
                ConsumerConfig.MAX_POLL_RECORDS_CONFIG,
                kafkaProperties.getConsumer().getMaxPollRecords());
        return props;
    }

    /** 生产者工厂 */
    @Bean
    @ConditionalOnMissingBean(ProducerFactory.class)
    public ProducerFactory<String, Object> producerFactory() {
        return new DefaultKafkaProducerFactory<>(producerConfigs());
    }

    /** 消费者工厂 */
    @Bean
    @ConditionalOnMissingBean(ConsumerFactory.class)
    public ConsumerFactory<String, Object> consumerFactory() {
        return new DefaultKafkaConsumerFactory<>(consumerConfigs());
    }

    /** KafkaTemplate */
    @Bean
    @ConditionalOnMissingBean(KafkaTemplate.class)
    public KafkaTemplate<String, Object> kafkaTemplate(
            ProducerFactory<String, Object> producerFactory) {
        return new KafkaTemplate<>(producerFactory);
    }

    /** Header构建器 */
    @Bean
    @ConditionalOnMissingBean(KafkaHeaderBuilder.class)
    public KafkaHeaderBuilder kafkaHeaderBuilder() {
        return new KafkaHeaderBuilder();
    }

    /** 封装的KafkaTemplate */
    @Bean
    @ConditionalOnMissingBean(AiKafkaTemplate.class)
    public AiKafkaTemplate aiKafkaTemplate(
            KafkaTemplate<String, Object> kafkaTemplate, KafkaHeaderBuilder headerBuilder) {
        return new AiKafkaTemplate(kafkaTemplate, headerBuilder, kafkaProperties);
    }

    /** 监听器容器工厂 */
    @Bean
    @ConditionalOnMissingBean(ConcurrentKafkaListenerContainerFactory.class)
    public ConcurrentKafkaListenerContainerFactory<String, Object> kafkaListenerContainerFactory(
            ConsumerFactory<String, Object> consumerFactory) {
        ConcurrentKafkaListenerContainerFactory<String, Object> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory);
        factory.setConcurrency(kafkaProperties.getListener().getConcurrency());
        factory.getContainerProperties().setAckMode(ContainerProperties.AckMode.MANUAL);
        return factory;
    }

    /** Kafka事件总线 */
    @Bean
    @ConditionalOnMissingBean(KafkaEventBus.class)
    public KafkaEventBus kafkaEventBus(AiKafkaTemplate aiKafkaTemplate) {
        return new KafkaEventBus(aiKafkaTemplate);
    }
}
