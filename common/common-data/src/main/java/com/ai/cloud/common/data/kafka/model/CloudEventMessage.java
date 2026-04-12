package com.ai.cloud.common.data.kafka.model;

import java.time.Instant;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 统一消息模型 (遵循 CloudEvents v1.0 规范)
 * 所有 Kafka 消息必须使用此包装类，确保字段标准化、可追溯
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-12
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CloudEventMessage<T> {

    /** 消息唯一 ID (UUID v4) */
    private String id;

    /** 消息类型 (如: user.registered, order.created) */
    private String type;

    /** 消息来源 (如: rbac-service, order-service) */
    private String source;

    /** 数据内容类型 (默认 application/json) */
    private String datacontenttype = "application/json";

    /** 事件发生时间 (ISO 8601) */
    private String time;

    /** 业务数据载体 */
    private T data;

    /** 扩展字段 (如 traceId, userId) */
    private Extension extension;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Extension {
        private String traceId;
        private String userId;
    }

    /**
     * 快速构建消息
     */
    public static <T> CloudEventMessage<T> of(String type, String source, T data) {
        return CloudEventMessage.<T>builder()
                .id(UUID.randomUUID().toString())
                .type(type)
                .source(source)
                .time(Instant.now().toString())
                .data(data)
                .build();
    }
}
