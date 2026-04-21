package com.ai.cloud.common.core.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 通用状态枚举 (0-禁用, 1-启用)
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-20
 */
@Getter
@AllArgsConstructor
public enum CommonStatusEnum {

    /** 禁用 */
    DISABLED(0, "禁用"),

    /** 启用 */
    ENABLED(1, "启用");

    /** 状态代码 */
    private final int code;

    /** 状态描述 */
    private final String description;

    /**
     * 根据代码获取枚举
     *
     * @param code 状态代码
     * @return 枚举值，未找到返回 null
     */
    public static CommonStatusEnum getByCode(int code) {
        for (CommonStatusEnum status : values()) {
            if (status.getCode() == code) {
                return status;
            }
        }
        return null;
    }
}
