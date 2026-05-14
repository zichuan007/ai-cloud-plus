package com.ai.cloud.rbac.consumer;

import static com.ai.cloud.common.data.kafka.KafkaConstants.TOPIC_OPERATION_LOG;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.ai.cloud.common.data.kafka.model.CloudEventMessage;
import com.ai.cloud.common.log.model.OperationLogRecord;
import com.ai.cloud.rbac.converter.OperationLogConverter;
import com.ai.cloud.rbac.dao.entity.SysOperationLog;
import com.ai.cloud.rbac.service.SysOperationLogService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 操作日志 Kafka 消费者 (日志中心) 监听 operation-log-topic，将日志写入数据库
 *
 * @author libin
 * @version V1.2
 * @since 2026-04-18
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OperationLogConsumer {

    private final SysOperationLogService logService;
    private final ObjectMapper objectMapper;
    private final OperationLogConverter logConverter;

    /**
     * 监听操作日志 Topic
     *
     * @param payload JSON 字符串消息
     */
    @KafkaListener(topics = TOPIC_OPERATION_LOG, groupId = "rbac-log-group")
    public void consumeLog(String payload) {
        try {
            // 1. 反序列化 JSON
            CloudEventMessage<OperationLogRecord> message =
                    objectMapper.readValue(
                            payload,
                            new com.fasterxml.jackson.core.type.TypeReference<
                                    CloudEventMessage<OperationLogRecord>>() {});

            log.debug("收到操作日志消息: id={}, type={}", message.getId(), message.getType());

            if (message.getData() == null) {
                log.warn("日志消息内容为空: id={}", message.getId());
                return;
            }

            // 2. 使用 MapStruct 转换为数据库实体 (高性能、编译期检查)
            SysOperationLog entity = logConverter.toEntity(message);

            // 3. 保存入库
            logService.save(entity);
            log.info("操作日志入库成功: module={}, method={}", entity.getModule(), entity.getMethod());

        } catch (JsonProcessingException e) {
            log.error("操作日志消息反序列化失败", e);
        } catch (Exception e) {
            log.error("处理操作日志消息失败", e);
        }
    }
}
