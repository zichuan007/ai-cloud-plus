package com.ai.cloud.rbac.consumer;

import static com.ai.cloud.common.data.kafka.KafkaConstants.TOPIC_OPERATION_LOG;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.ai.cloud.common.data.kafka.model.CloudEventMessage;
import com.ai.cloud.common.log.model.OperationLogRecord;
import com.ai.cloud.rbac.dao.entity.SysOperationLog;
import com.ai.cloud.rbac.service.SysOperationLogService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 操作日志 Kafka 消费者 (日志中心)
 * 监听 operation-log-topic，将日志写入数据库
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-18
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OperationLogConsumer {

    private final SysOperationLogService logService;

    /**
     * 监听操作日志 Topic
     *
     * @param message CloudEvents 包装的消息
     */
    @KafkaListener(
            topics = TOPIC_OPERATION_LOG,
            groupId = "rbac-log-group")
    public void consumeLog(CloudEventMessage<OperationLogRecord> message) {

        try {
            log.debug("收到操作日志消息: id={}, type={}", message.getId(), message.getType());

            OperationLogRecord record = message.getData();
            if (record == null) {
                log.warn("日志消息内容为空: id={}", message.getId());
                return;
            }

            // 转换为数据库实体
            SysOperationLog entity = new SysOperationLog();
            entity.setModule(record.getModule());
            entity.setType(record.getType());
            entity.setDescription(record.getDescription());
            entity.setMethod(record.getMethod());
            entity.setRequestMethod(record.getRequestMethod());
            entity.setRequestUrl(record.getRequestUrl());
            entity.setRequestParams(record.getRequestParams());
            entity.setResponseResult(record.getResponseResult());
            entity.setIp(record.getIp());
            entity.setUserAgent(record.getUserAgent());
            entity.setUserId(record.getUserId());
            entity.setUsername(record.getUsername());
            entity.setTraceId(record.getTraceId());
            entity.setSuccess(record.getSuccess());
            entity.setException(record.getException());
            entity.setExecuteTime(record.getExecuteTime());

            // 处理时间
            if (record.getCreateTime() != null) {
                entity.setCreateTime(record.getCreateTime());
            } else if (message.getTime() != null) {
                try {
                    entity.setCreateTime(
                            LocalDateTime.ofInstant(
                                    Instant.parse(message.getTime()), ZoneId.systemDefault()));
                } catch (Exception e) {
                    entity.setCreateTime(LocalDateTime.now());
                }
            } else {
                entity.setCreateTime(LocalDateTime.now());
            }

            // 保存入库
            logService.save(entity);
            log.info("操作日志入库成功: module={}, method={}", entity.getModule(), entity.getMethod());

        } catch (Exception e) {
            log.error("处理操作日志消息失败: id={}", message.getId(), e);
            // 注意：这里不抛出异常，避免 Kafka 无限重试导致死循环
            // 实际生产中可以考虑进入死信队列 (DLQ)
        }
    }

}
