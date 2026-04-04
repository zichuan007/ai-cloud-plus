package com.ai.cloud.workflow.handler;

import java.time.LocalDateTime;

import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;

import com.ai.cloud.common.core.util.TraceIdUtil;
import com.ai.cloud.common.security.util.UserContextHolder;

/**
 * 工作流模块自动填充处理器 自动填充公共字段：创建时间、更新时间、调用链ID、是否删除、创建人、更新人
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-04
 */
@Component
public class WorkflowMetaObjectHandler implements MetaObjectHandler {

    @Override
    public void insertFill(MetaObject metaObject) {
        LocalDateTime now = LocalDateTime.now();

        this.strictInsertFill(metaObject, "createdTime", LocalDateTime.class, now);
        this.strictInsertFill(metaObject, "updatedTime", LocalDateTime.class, now);
        this.strictInsertFill(metaObject, "traceId", String.class, TraceIdUtil.getTraceId());
        this.strictInsertFill(metaObject, "deleted", Integer.class, 0);

        Long currentUserId = UserContextHolder.getCurrentUserId();
        String currentUsername = UserContextHolder.getCurrentUsername();

        this.strictInsertFill(metaObject, "createdBy", Long.class, currentUserId);
        this.strictInsertFill(metaObject, "createdName", String.class, currentUsername);
        this.strictInsertFill(metaObject, "updatedBy", Long.class, currentUserId);
        this.strictInsertFill(metaObject, "updatedName", String.class, currentUsername);
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        this.strictUpdateFill(metaObject, "updatedTime", LocalDateTime.class, LocalDateTime.now());
        this.strictUpdateFill(metaObject, "traceId", String.class, TraceIdUtil.getTraceId());

        Long currentUserId = UserContextHolder.getCurrentUserId();
        String currentUsername = UserContextHolder.getCurrentUsername();
        this.strictUpdateFill(metaObject, "updatedBy", Long.class, currentUserId);
        this.strictUpdateFill(metaObject, "updatedName", String.class, currentUsername);
    }
}
