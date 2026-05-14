package com.ai.cloud.workflow.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 审批动作枚举
 *
 * @author libin
 * @version V2.1.0
 * @since 2026-05-03
 */
@Getter
@AllArgsConstructor
public enum ApprovalActionEnum {

    /** 发起申请 */
    INITIATE("INITIATE", "发起申请"),

    /** 审批通过 */
    APPROVE("APPROVE", "审批通过"),

    /** 审批驳回 */
    REJECT("REJECT", "审批驳回"),

    /** 转办 */
    TRANSFER("TRANSFER", "转办"),

    /** 委派 */
    DELEGATE("DELEGATE", "委派"),

    /** 加签 */
    ADD_SIGN("ADD_SIGN", "加签"),

    /** 撤回 */
    RECALL("RECALL", "撤回"),

    /** 拿回 */
    RETRIEVE("RETRIEVE", "拿回"),

    /** 会签 */
    COSIGNATURE("COSIGNATURE", "会签"),

    /** 转交 */
    REDIRECT("REDIRECT", "转交"),

    /** 终止 */
    TERMINATE("TERMINATE", "终止"),

    /** 批量审批 */
    BATCH_APPROVE("BATCH_APPROVE", "批量审批");

    private final String code;
    private final String description;

    public static ApprovalActionEnum getByCode(String code) {
        for (ApprovalActionEnum action : values()) {
            if (action.getCode().equals(code)) {
                return action;
            }
        }
        return null;
    }
}
