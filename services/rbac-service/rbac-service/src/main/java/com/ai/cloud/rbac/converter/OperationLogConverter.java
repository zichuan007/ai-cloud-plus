package com.ai.cloud.rbac.converter;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;

import com.ai.cloud.common.data.kafka.model.CloudEventMessage;
import com.ai.cloud.common.log.model.OperationLogRecord;
import com.ai.cloud.rbac.dao.entity.SysOperationLog;

/**
 * 操作日志转换器 (MapStruct)
 * 将 Kafka 消息中的日志记录转换为数据库实体
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-18
 */
@Mapper(componentModel = "spring")
public interface OperationLogConverter {

    OperationLogConverter INSTANCE = Mappers.getMapper(OperationLogConverter.class);

    /**
     * 将 CloudEventMessage 转换为 SysOperationLog 实体
     *
     * @param message Kafka 消息
     * @return 数据库实体
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createTime", source = "message", qualifiedByName = "extractTime")
    @Mapping(target = "updateTime", ignore = true)
    // 业务字段映射 (从 message.data 中获取)
    @Mapping(target = "userId", source = "data.userId")
    @Mapping(target = "username", source = "data.username")
    @Mapping(target = "module", source = "data.module")
    @Mapping(target = "type", source = "data.type")
    @Mapping(target = "description", source = "data.description")
    @Mapping(target = "method", source = "data.method")
    @Mapping(target = "requestUrl", source = "data.requestUrl")
    @Mapping(target = "requestMethod", source = "data.requestMethod")
    @Mapping(target = "requestParams", source = "data.requestParams")
    @Mapping(target = "responseResult", source = "data.responseResult")
    @Mapping(target = "ip", source = "data.ip")
    @Mapping(target = "userAgent", source = "data.userAgent")
    @Mapping(target = "executeTime", source = "data.executeTime")
    @Mapping(target = "success", source = "data.success")
    @Mapping(target = "exception", source = "data.exception")
    // 审计字段 (由 MetaObjectHandler 自动填充，此处忽略)
    @Mapping(target = "createUserId", ignore = true)
    @Mapping(target = "createUserNo", ignore = true)
    @Mapping(target = "createUserName", ignore = true)
    @Mapping(target = "updateUserId", ignore = true)
    @Mapping(target = "updateUserNo", ignore = true)
    @Mapping(target = "updateUserName", ignore = true)
    @Mapping(target = "deleteFlag", ignore = true)
    @Mapping(target = "validStatus", ignore = true)
    @Mapping(target = "traceId", source = "data.traceId")
    @Mapping(target = "remark", ignore = true)
    @Mapping(target = "dataVersion", ignore = true)
    SysOperationLog toEntity(CloudEventMessage<OperationLogRecord> message);

    /**
     * 自定义时间提取逻辑
     * 优先使用 record.createTime，其次使用 message.time
     */
    @Named("extractTime")
    default LocalDateTime extractTime(CloudEventMessage<OperationLogRecord> message) {
        if (message.getData() != null && message.getData().getCreateTime() != null) {
            return message.getData().getCreateTime();
        }
        if (message.getTime() != null) {
            try {
                return LocalDateTime.ofInstant(
                        Instant.parse(message.getTime()), ZoneId.systemDefault());
            } catch (Exception e) {
                return LocalDateTime.now();
            }
        }
        return LocalDateTime.now();
    }
}
