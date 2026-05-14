package com.ai.cloud.workflow.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 审批模式枚举 (会签/或签/顺签)
 *
 * @author libin
 * @version V2.1.0
 * @since 2026-05-03
 */
@Getter
@AllArgsConstructor
public enum ApproveModeEnum {

    /** 或签 (一人通过即可) */
    ANY("ANY", "或签"),

    /** 会签 (所有人通过) */
    ALL("ALL", "会签"),

    /** 顺签 (依次审批) */
    SEQUENTIAL("SEQUENTIAL", "顺签");

    private final String code;
    private final String description;

    public static ApproveModeEnum getByCode(String code) {
        for (ApproveModeEnum mode : values()) {
            if (mode.getCode().equals(code)) {
                return mode;
            }
        }
        return null;
    }
}
