package com.ai.cloud.workflow.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 审批人分配类型枚举
 *
 * @author libin
 * @version V2.1.0
 * @since 2026-05-03
 */
@Getter
@AllArgsConstructor
public enum AssigneeTypeEnum {

    /** 指定用户 */
    USER("USER", "指定用户"),

    /** 指定角色 */
    ROLE("ROLE", "指定角色"),

    /** 指定部门 */
    DEPT("DEPT", "指定部门"),

    /** 指定岗位 */
    POST("POST", "指定岗位"),

    /** API 动态获取 */
    API("API", "API 动态获取");

    private final String code;
    private final String description;

    public static AssigneeTypeEnum getByCode(String code) {
        for (AssigneeTypeEnum type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }
}
