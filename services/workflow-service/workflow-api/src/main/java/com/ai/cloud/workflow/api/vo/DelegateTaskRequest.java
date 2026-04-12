package com.ai.cloud.workflow.api.vo;

import java.util.List;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;

import lombok.Data;

/**
 * 任务委派请求 DTO
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-12
 */
@Data
public class DelegateTaskRequest {

    /** 任务ID */
    @NotBlank(message = "任务ID不能为空")
    private String taskId;

    /** 被委派人ID */
    @NotEmpty(message = "被委派人ID不能为空")
    private Long delegateUserId;

    /** 委派原因 */
    private String reason;
}
