package com.ai.cloud.common.log.service;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.ai.cloud.common.log.entity.SysOperationLog;
import com.ai.cloud.common.log.mapper.SysOperationLogMapper;
import com.ai.cloud.common.log.model.OperationLogRecord;

import lombok.extern.slf4j.Slf4j;

/**
 * 系统操作日志服务类
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-17
 */
@Service
@Slf4j
public class SysOperationLogService extends ServiceImpl<SysOperationLogMapper, SysOperationLog> {

    /**
     * 异步保存操作日志到数据库 注意：此方法由独立线程池调用，不会阻塞主业务线程
     *
     * @param record 操作日志记录对象
     */
    @Async("logTaskExecutor")
    public void saveLogAsync(OperationLogRecord record) {
        try {
            SysOperationLog logEntity = new SysOperationLog();
            logEntity.setTraceId(record.getTraceId());
            logEntity.setUserId(record.getUserId());
            logEntity.setUsername(record.getUsername());
            logEntity.setModule(record.getModule());
            logEntity.setType(record.getType());
            logEntity.setDescription(record.getDescription());
            logEntity.setMethod(record.getMethod());
            logEntity.setRequestUrl(record.getRequestUrl());
            logEntity.setRequestMethod(record.getRequestMethod());
            logEntity.setRequestParams(record.getRequestParams());
            logEntity.setResponseResult(record.getResponseResult());
            logEntity.setIp(record.getIp());
            logEntity.setUserAgent(record.getUserAgent());
            logEntity.setExecuteTime(record.getExecuteTime());
            logEntity.setSuccess(record.getSuccess());
            logEntity.setException(record.getException());
            logEntity.setCreateTime(record.getCreateTime());

            // 使用 MyBatis-Plus 提供的方法保存
            this.save(logEntity);
        } catch (Exception e) {
            log.error("异步保存操作日志失败", e);
        }
    }
}
