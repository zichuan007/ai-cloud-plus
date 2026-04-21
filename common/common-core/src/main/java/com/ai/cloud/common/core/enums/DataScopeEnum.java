package com.ai.cloud.common.core.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 数据权限范围枚举
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-20
 */
@Getter
@AllArgsConstructor
public enum DataScopeEnum {

    /** 全部数据 */
    ALL(1, "全部数据"),

    /** 本部门数据 */
    DEPT_ONLY(2, "本部门数据"),

    /** 本部门及下级数据 */
    DEPT_AND_CHILD(3, "本部门及下级"),

    /** 仅本人数据 */
    SELF_ONLY(4, "仅本人数据"),

    /** 自定义权限 */
    CUSTOM(5, "自定义权限");

    /** 权限代码 */
    private final int code;

    /** 权限描述 */
    private final String description;

    /**
     * 根据代码获取枚举
     *
     * @param code 权限代码
     * @return 枚举值，未找到返回默认 SELF_ONLY (仅本人)
     */
    public static DataScopeEnum getByCode(int code) {
        for (DataScopeEnum scope : values()) {
            if (scope.getCode() == code) {
                return scope;
            }
        }
        return SELF_ONLY;
    }
}
