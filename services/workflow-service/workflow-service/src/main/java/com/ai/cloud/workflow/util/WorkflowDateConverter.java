package com.ai.cloud.workflow.util;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * 工作流日期转换工具 统一处理 Date 与 LocalDateTime 之间的转换，避免在多个 Service 中重复实现
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-12
 */
public final class WorkflowDateConverter {

    private WorkflowDateConverter() {
        // 工具类禁止实例化
    }

    /**
     * 将 java.util.Date 转换为 LocalDateTime
     *
     * @param date 日期对象
     * @return LocalDateTime，若输入为 null 则返回 null
     */
    public static LocalDateTime toLocalDateTime(java.util.Date date) {
        if (date == null) {
            return null;
        }
        return Instant.ofEpochMilli(date.getTime())
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime();
    }

    /**
     * 将 LocalDateTime 转换为 java.util.Date
     *
     * @param localDateTime 本地日期时间
     * @return Date，若输入为 null 则返回 null
     */
    public static java.util.Date toDate(LocalDateTime localDateTime) {
        if (localDateTime == null) {
            return null;
        }
        return java.util.Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
    }
}
