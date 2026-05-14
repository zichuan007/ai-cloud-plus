package com.ai.cloud.workflow.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 任务状态枚举
 *
 * @author libin
 * @version V2.1.0
 * @since 2026-05-03
 */
@Getter
@AllArgsConstructor
public enum TaskStatusEnum {

    /** 待处理 */
    PENDING("PENDING", "待处理"),

    /** 已完成 */
    COMPLETED("COMPLETED", "已完成"),

    /** 已取消 */
    CANCELED("CANCELED", "已取消");

    private final String code;
    private final String description;

    public static TaskStatusEnum getByCode(String code) {
        for (TaskStatusEnum status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }
}
