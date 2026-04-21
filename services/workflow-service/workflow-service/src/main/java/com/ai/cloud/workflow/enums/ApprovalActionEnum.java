package com.ai.cloud.workflow.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 审批动作枚举
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-20
 */
@Getter
@AllArgsConstructor
public enum ApprovalActionEnum {

    /** 同意 */
    APPROVE("APPROVE", "同意"),

    /** 拒绝 */
    REJECT("REJECT", "拒绝"),

    /** 转交 */
    REDIRECT("REDIRECT", "转交"),

    /** 委派 */
    DELEGATE("DELEGATE", "委派"),

    /** 终止 */
    TERMINATE("TERMINATE", "终止");

    /** 动作代码 */
    private final String code;

    /** 动作描述 */
    private final String description;

    /**
     * 根据代码获取枚举
     *
     * @param code 动作代码
     * @return 枚举值，未找到返回 null
     */
    public static ApprovalActionEnum getByCode(String code) {
        if (code == null) {
            return null;
        }
        for (ApprovalActionEnum action : values()) {
            if (action.getCode().equals(code)) {
                return action;
            }
        }
        return null;
    }
}
