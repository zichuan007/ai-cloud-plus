package com.ai.cloud.workflow.api.vo;

import java.util.List;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;

import lombok.Data;

/**
 * 任务加签请求 DTO
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-12
 */
@Data
public class AddSignerRequest {

    /** 任务ID */
    @NotBlank(message = "任务ID不能为空")
    private String taskId;

    /** 加签人ID列表 */
    @NotEmpty(message = "加签人列表不能为空")
    private List<Long> userIds;

    /** 加签类型 (BEFORE/AFTER) */
    private String addSignType = "AFTER";

    /** 加签原因 */
    private String reason;
}
