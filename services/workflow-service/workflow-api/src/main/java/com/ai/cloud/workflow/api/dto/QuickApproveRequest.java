package com.ai.cloud.workflow.api.dto;

import javax.validation.constraints.NotBlank;

import lombok.Data;

/**
 * 快捷审批请求 DTO
 *
 * @author libin
 * @version V2.1.0
 * @since 2026-05-04
 */
@Data
public class QuickApproveRequest {

    /** 审批动作: APPROVE / REJECT */
    @NotBlank(message = "审批动作不能为空")
    private String action;

    /** 审批意见 */
    private String comment;

    /** 操作人 ID */
    @NotBlank(message = "操作人 ID 不能为空")
    private String operatorId;

    /** 操作人姓名 */
    private String operatorName;
}
