package com.ai.cloud.common.log.model;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 操作日志实体
 *
 * @author libin
 * @version V1.1
 * @since 2026-04-10
 */
@Data
public class OperationLogRecord {

    private String traceId;
    private String module;
    private String type;
    private String description;
    private String method;
    private String requestMethod;
    private String requestUrl;
    private String requestParams;
    private String responseResult;
    private String ip;
    private String userAgent;
    private String userId;
    private String username;
    private Long executeTime;
    private Boolean success;
    private String exception;
    private LocalDateTime createTime;
}
