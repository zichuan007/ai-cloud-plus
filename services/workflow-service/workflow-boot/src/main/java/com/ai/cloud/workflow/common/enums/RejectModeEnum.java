package com.ai.cloud.workflow.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 驳回模式枚举
 *
 * @author libin
 * @version V2.1.0
 * @since 2026-05-03
 */
@Getter
@AllArgsConstructor
public enum RejectModeEnum {

    /** 驳回到发起人 */
    INITIATOR("INITIATOR", "驳回到发起人"),

    /** 驳回到上一节点 */
    PREVIOUS("PREVIOUS", "驳回到上一节点"),

    /** 驳回到自定义节点 */
    CUSTOM("CUSTOM", "驳回到自定义节点"),

    /** 走 BPMN 连线 */
    BPMN("BPMN", "走 BPMN 连线");

    private final String code;
    private final String description;

    public static RejectModeEnum getByCode(String code) {
        for (RejectModeEnum mode : values()) {
            if (mode.getCode().equals(code)) {
                return mode;
            }
        }
        return null;
    }
}
