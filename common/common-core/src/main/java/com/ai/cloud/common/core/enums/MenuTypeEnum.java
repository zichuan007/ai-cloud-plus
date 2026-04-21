package com.ai.cloud.common.core.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 菜单类型枚举
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-20
 */
@Getter
@AllArgsConstructor
public enum MenuTypeEnum {

    /** 目录 */
    DIRECTORY(1, "目录"),

    /** 菜单 */
    MENU(2, "菜单"),

    /** 按钮 */
    BUTTON(3, "按钮");

    /** 类型代码 */
    private final int code;

    /** 类型描述 */
    private final String description;

    /**
     * 根据代码获取枚举
     *
     * @param code 类型代码
     * @return 枚举值，未找到返回 null
     */
    public static MenuTypeEnum getByCode(int code) {
        for (MenuTypeEnum type : values()) {
            if (type.getCode() == code) {
                return type;
            }
        }
        return null;
    }
}
