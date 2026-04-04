package com.ai.cloud.common.kafka.event;

import java.io.Serializable;
import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonTypeInfo;

/**
 * 领域事件基类 提供事件的基本属性和元数据
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.CLASS, include = JsonTypeInfo.As.PROPERTY, property = "@class")
public abstract class DomainEvent implements Serializable {

    /** 事件唯一标识 */
    private String eventId;

    /** 事件类型 */
    private String eventType;

    /** 事件版本 */
    private String version = "1.0";

    /** 发生时间 */
    private Instant occurredAt;

    /** 聚合根ID */
    private String aggregateId;

    /** 聚合根类型 */
    private String aggregateType;

    /** 事件源服务 */
    private String sourceService;

    /** 关联ID (用于分布式追踪) */
    private String correlationId;

    /** 用户ID (操作者) */
    private String userId;

    /** 租户ID */
    private String tenantId;

    public DomainEvent() {
        this.occurredAt = Instant.now();
    }

    // Getters and Setters
    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public Instant getOccurredAt() {
        return occurredAt;
    }

    public void setOccurredAt(Instant occurredAt) {
        this.occurredAt = occurredAt;
    }

    public String getAggregateId() {
        return aggregateId;
    }

    public void setAggregateId(String aggregateId) {
        this.aggregateId = aggregateId;
    }

    public String getAggregateType() {
        return aggregateType;
    }

    public void setAggregateType(String aggregateType) {
        this.aggregateType = aggregateType;
    }

    public String getSourceService() {
        return sourceService;
    }

    public void setSourceService(String sourceService) {
        this.sourceService = sourceService;
    }

    public String getCorrelationId() {
        return correlationId;
    }

    public void setCorrelationId(String correlationId) {
        this.correlationId = correlationId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getTenantId() {
        return tenantId;
    }

    public void setTenantId(String tenantId) {
        this.tenantId = tenantId;
    }
}
