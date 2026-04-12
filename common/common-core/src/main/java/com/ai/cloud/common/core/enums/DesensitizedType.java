package com.ai.cloud.common.core.enums;

import java.util.function.Function;

import cn.hutool.core.util.DesensitizedUtil;

/**
 * 脱敏类型枚举
 * 定义常见的脱敏规则
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-12
 */
public enum DesensitizedType {

    /**
     * 手机号：隐藏中间 4 位 (138****1234)
     */
    PHONE(DesensitizedUtil::mobilePhone),

    /**
     * 邮箱：隐藏用户名部分 (a***@example.com)
     */
    EMAIL(DesensitizedUtil::email),

    /**
     * 身份证号：隐藏中间 10 位 (110***********1234)
     */
    ID_CARD(s -> DesensitizedUtil.idCardNum(s, 1, 2)),

    /**
     * 银行卡号：隐藏中间 10 位 (6222***********1234)
     */
    BANK_CARD(DesensitizedUtil::bankCard),

    /**
     * 中文名：隐藏姓氏 (三)
     */
    CHINESE_NAME(DesensitizedUtil::chineseName),

    /**
     * 地址：隐藏门牌号 (北京市朝阳区****)
     */
    ADDRESS(s -> DesensitizedUtil.address(s, 8)),

    /**
     * 密码：全部隐藏 (******)
     */
    PASSWORD(s -> "******");

    private final Function<String, String> desensitizer;

    DesensitizedType(Function<String, String> desensitizer) {
        this.desensitizer = desensitizer;
    }

    public Function<String, String> getDesensitizer() {
        return desensitizer;
    }
}
