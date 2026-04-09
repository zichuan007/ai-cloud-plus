package com.ai.cloud.workflow.handler;

import java.time.LocalDateTime;

import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;

import com.ai.cloud.common.core.util.TraceIdUtil;
import com.ai.cloud.common.security.util.UserContextHolder;

/**
 * 工作流模块自动填充处理器 自动填充公共字段：创建时间、更新时间、调用链ID、逻辑删除、创建人、更新人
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

        // 填充标准审计字段
        this.strictInsertFill(metaObject, "createTime", LocalDateTime.class, now);
        this.strictInsertFill(metaObject, "updateTime", LocalDateTime.class, now);
        this.strictInsertFill(metaObject, "traceId", String.class, TraceIdUtil.getTraceId());
        this.strictInsertFill(metaObject, "deleteFlag", Integer.class, 0);
        this.strictInsertFill(metaObject, "validStatus", Integer.class, 1);
        this.strictInsertFill(metaObject, "dataVersion", Integer.class, 0);

        // 填充用户信息字段
        Long currentUserId = UserContextHolder.getCurrentUserId();
        String currentUsername = UserContextHolder.getCurrentUsername();

        this.strictInsertFill(metaObject, "createUserId", Long.class, currentUserId);
        this.strictInsertFill(metaObject, "createUserName", String.class, currentUsername);
        this.strictInsertFill(metaObject, "updateUserId", Long.class, currentUserId);
        this.strictInsertFill(metaObject, "updateUserName", String.class, currentUsername);
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        this.strictUpdateFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
        this.strictUpdateFill(metaObject, "traceId", String.class, TraceIdUtil.getTraceId());

        Long currentUserId = UserContextHolder.getCurrentUserId();
        String currentUsername = UserContextHolder.getCurrentUsername();
        this.strictUpdateFill(metaObject, "updateUserId", Long.class, currentUserId);
        this.strictUpdateFill(metaObject, "updateUserName", String.class, currentUsername);
    }
}
