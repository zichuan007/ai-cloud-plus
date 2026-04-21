package com.ai.cloud.common.core.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 通知渠道枚举
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-20
 */
@Getter
@AllArgsConstructor
public enum ChannelEnum {

    /** 飞书 */
    FEISHU("feishu", "飞书"),

    /** 钉钉 */
    DINGTALK("dingtalk", "钉钉"),

    /** 企业微信 */
    WECHAT_WORK("wechat_work", "企业微信");

    /** 渠道代码 */
    private final String code;

    /** 渠道描述 */
    private final String description;

    /**
     * 根据代码获取枚举
     *
     * @param code 渠道代码
     * @return 枚举值，未找到返回 null
     */
    public static ChannelEnum getByCode(String code) {
        if (code == null) {
            return null;
        }
        for (ChannelEnum channel : values()) {
            if (channel.getCode().equals(code)) {
                return channel;
            }
        }
        return null;
    }

    /**
     * 根据代码获取描述
     *
     * @param code 渠道代码
     * @return 描述信息，未找到返回原代码
     */
    public static String getDescriptionByCode(String code) {
        ChannelEnum channel = getByCode(code);
        return channel != null ? channel.getDescription() : code;
    }
}
