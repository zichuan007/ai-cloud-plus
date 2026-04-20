package com.ai.cloud.common.data.kafka.producer;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;
import org.springframework.util.concurrent.ListenableFuture;
import org.springframework.util.concurrent.ListenableFutureCallback;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.ai.cloud.common.data.kafka.model.CloudEventMessage;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 增强版 Kafka 生产者 支持 CloudEvents 模型自动序列化与发送结果追踪
 *
 * @author libin
 * @version V1.1
 * @since 2026-04-12
 */
@Slf4j
@Component
@RequiredArgsConstructor
@SuppressWarnings("rawtypes")
public class CloudEventKafkaProducer {

    private final KafkaTemplate kafkaTemplate;
    private final ObjectMapper objectMapper;

    /** 发送 CloudEvents 消息 */
    public <T> void send(String topic, CloudEventMessage<T> event) {
        try {
            // 将对象转换为 JSON 字符串，以适配 StringSerializer
            String jsonPayload = objectMapper.writeValueAsString(event);

            ListenableFuture<SendResult<String, Object>> future =
                    kafkaTemplate.send(topic, event.getId(), jsonPayload);

            future.addCallback(
                    new ListenableFutureCallback<SendResult<String, Object>>() {
                        @Override
                        public void onSuccess(SendResult<String, Object> result) {
                            log.info(
                                    "✅ Kafka 消息发送成功: topic={}, id={}, partition={}, offset={}",
                                    topic,
                                    event.getId(),
                                    result.getRecordMetadata().partition(),
                                    result.getRecordMetadata().offset());
                        }

                        @Override
                        public void onFailure(Throwable ex) {
                            log.error("❌ Kafka 消息发送失败: topic={}, id={}", topic, event.getId(), ex);
                        }
                    });
        } catch (JsonProcessingException e) {
            log.error("❌ Kafka 消息序列化失败: topic={}, id={}", topic, event.getId(), e);
        }
    }
}
