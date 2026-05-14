package com.ai.cloud.workflow.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 流程实例状态枚举
 *
 * @author libin
 * @version V2.1.0
 * @since 2026-05-03
 */
@Getter
@AllArgsConstructor
public enum ProcessStatusEnum {

    /** 运行中 */
    RUNNING("RUNNING", "运行中"),

    /** 已完成 */
    COMPLETED("COMPLETED", "已完成"),

    /** 已终止 */
    TERMINATED("TERMINATED", "已终止"),

    /** 已挂起 */
    SUSPENDED("SUSPENDED", "已挂起"),

    /** 已取消 */
    CANCELED("CANCELED", "已取消");

    private final String code;
    private final String description;

    public static ProcessStatusEnum getByCode(String code) {
        for (ProcessStatusEnum status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }
}
