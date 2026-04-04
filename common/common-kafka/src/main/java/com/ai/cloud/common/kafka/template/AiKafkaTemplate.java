package com.ai.cloud.common.kafka.template;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.util.concurrent.ListenableFuture;
import org.springframework.util.concurrent.ListenableFutureCallback;

import com.ai.cloud.common.kafka.config.KafkaProperties;
import com.ai.cloud.common.kafka.header.KafkaHeaderBuilder;

/**
 * 增强型KafkaTemplate封装 提供异步发送、批量发送、消息追踪等功能
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
public class AiKafkaTemplate {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final KafkaHeaderBuilder headerBuilder;
    private final KafkaProperties kafkaProperties;

    public AiKafkaTemplate(
            KafkaTemplate<String, Object> kafkaTemplate,
            KafkaHeaderBuilder headerBuilder,
            KafkaProperties kafkaProperties) {
        this.kafkaTemplate = kafkaTemplate;
        this.headerBuilder = headerBuilder;
        this.kafkaProperties = kafkaProperties;
    }

    /** 异步发送消息 */
    public CompletableFuture<SendResult<String, Object>> sendAsync(
            String topic, String key, Object payload) {
        try {
            String messageId = KafkaHeaderBuilder.generateMessageId();
            String correlationId = KafkaHeaderBuilder.generateCorrelationId();

            ProducerRecord<String, Object> record = new ProducerRecord<>(topic, key, payload);

            var headers =
                    headerBuilder
                            .reset()
                            .messageId(messageId)
                            .correlationId(correlationId)
                            .timestamp(System.currentTimeMillis())
                            .sourceService(kafkaProperties.getConsumer().getGroupId())
                            .build();

            // 将Headers添加到record中
            headers.forEach(header -> record.headers().add(header));

            ListenableFuture<SendResult<String, Object>> listenableFuture =
                    kafkaTemplate.send(record);
            return toCompletableFuture(listenableFuture);
        } catch (Exception e) {
            throw new com.ai.cloud.common.kafka.exception.KafkaSendException(
                    topic, key, payload, e);
        }
    }

    /** 异步发送消息（带自定义Headers） */
    public CompletableFuture<SendResult<String, Object>> sendAsync(
            String topic, String key, Object payload, java.util.Map<String, String> customHeaders) {
        try {
            String messageId = KafkaHeaderBuilder.generateMessageId();
            String correlationId = KafkaHeaderBuilder.generateCorrelationId();

            KafkaHeaderBuilder builder =
                    headerBuilder
                            .reset()
                            .messageId(messageId)
                            .correlationId(correlationId)
                            .timestamp(System.currentTimeMillis())
                            .sourceService(kafkaProperties.getConsumer().getGroupId());

            if (customHeaders != null) {
                customHeaders.forEach(builder::custom);
            }

            var headers = builder.build();

            ProducerRecord<String, Object> record = new ProducerRecord<>(topic, key, payload);

            // 将Headers添加到record中
            headers.forEach(header -> record.headers().add(header));

            ListenableFuture<SendResult<String, Object>> listenableFuture =
                    kafkaTemplate.send(record);
            return toCompletableFuture(listenableFuture);
        } catch (Exception e) {
            throw new com.ai.cloud.common.kafka.exception.KafkaSendException(
                    topic, key, payload, e);
        }
    }

    /** 同步发送消息 */
    public SendResult<String, Object> sendSync(String topic, String key, Object payload) {
        try {
            String messageId = KafkaHeaderBuilder.generateMessageId();
            String correlationId = KafkaHeaderBuilder.generateCorrelationId();

            ProducerRecord<String, Object> record = new ProducerRecord<>(topic, key, payload);

            var headers =
                    headerBuilder
                            .reset()
                            .messageId(messageId)
                            .correlationId(correlationId)
                            .timestamp(System.currentTimeMillis())
                            .sourceService(kafkaProperties.getConsumer().getGroupId())
                            .build();

            // 将Headers添加到record中
            headers.forEach(header -> record.headers().add(header));

            ListenableFuture<SendResult<String, Object>> listenableFuture =
                    kafkaTemplate.send(record);
            try {
                return listenableFuture.get(); // Blocking call
            } catch (Exception e) {
                throw new com.ai.cloud.common.kafka.exception.KafkaSendException(
                        topic, key, payload, e);
            }
        } catch (Exception e) {
            throw new com.ai.cloud.common.kafka.exception.KafkaSendException(
                    topic, key, payload, e);
        }
    }

    /** 批量发送消息 */
    public BatchSendResult sendBatch(String topic, List<KafkaMessage<String, Object>> messages) {
        BatchSendResult result = new BatchSendResult();

        for (KafkaMessage<String, Object> message : messages) {
            try {
                CompletableFuture<SendResult<String, Object>> future =
                        sendAsync(topic, message.getKey(), message.getPayload());

                future.whenComplete(
                        (sendResult, throwable) -> {
                            if (throwable != null) {
                                result.addFailure(message.getKey(), throwable);
                            } else {
                                result.addSuccess(sendResult);
                            }
                        });

                result.addFuture(future);
            } catch (Exception e) {
                result.addFailure(message.getKey(), e);
            }
        }

        return result;
    }

    /** 发送带关联ID的消息（用于分布式追踪） */
    public CompletableFuture<SendResult<String, Object>> sendWithCorrelation(
            String topic, String key, Object payload, String correlationId) {
        try {
            String messageId = KafkaHeaderBuilder.generateMessageId();

            ProducerRecord<String, Object> record = new ProducerRecord<>(topic, key, payload);

            var headers =
                    headerBuilder
                            .reset()
                            .messageId(messageId)
                            .correlationId(
                                    correlationId != null
                                            ? correlationId
                                            : KafkaHeaderBuilder.generateCorrelationId())
                            .timestamp(System.currentTimeMillis())
                            .sourceService(kafkaProperties.getConsumer().getGroupId())
                            .build();

            // 将Headers添加到record中
            headers.forEach(header -> record.headers().add(header));

            ListenableFuture<SendResult<String, Object>> listenableFuture =
                    kafkaTemplate.send(record);
            return toCompletableFuture(listenableFuture);
        } catch (Exception e) {
            throw new com.ai.cloud.common.kafka.exception.KafkaSendException(
                    topic, key, payload, e);
        }
    }

    /** 获取原始KafkaTemplate */
    public KafkaTemplate<String, Object> getKafkaTemplate() {
        return kafkaTemplate;
    }

    /** 将ListenableFuture转换为CompletableFuture */
    private CompletableFuture<SendResult<String, Object>> toCompletableFuture(
            ListenableFuture<SendResult<String, Object>> listenableFuture) {
        CompletableFuture<SendResult<String, Object>> completableFuture = new CompletableFuture<>();

        listenableFuture.addCallback(
                new ListenableFutureCallback<SendResult<String, Object>>() {
                    @Override
                    public void onSuccess(SendResult<String, Object> result) {
                        completableFuture.complete(result);
                    }

                    @Override
                    public void onFailure(Throwable ex) {
                        completableFuture.completeExceptionally(ex);
                    }
                });

        return completableFuture;
    }
}
