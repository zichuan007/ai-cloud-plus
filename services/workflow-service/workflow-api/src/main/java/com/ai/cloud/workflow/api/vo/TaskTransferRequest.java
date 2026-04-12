package com.ai.cloud.workflow.api.vo;

import javax.validation.constraints.NotNull;

import lombok.Data;

/**
 * 任务转办请求 DTO
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-12
 */
@Data
public class TaskTransferRequest {

    /** 目标用户ID */
    @NotNull(message = "目标用户ID不能为空")
    private Long targetUserId;

    /** 转办原因 */
    private String reason;
}
