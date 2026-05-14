package com.ai.cloud.workflow.api.dto;

import java.time.LocalDateTime;

import javax.validation.constraints.NotBlank;

import lombok.Data;

/**
 * 待办同步请求 DTO
 *
 * @author libin
 * @version V2.1.0
 * @since 2026-05-04
 */
@Data
public class TaskSyncRequest {

    /** 应用编码 (由 Header X-App-Code 提供，此处仅做校验) */
    @NotBlank(message = "应用编码不能为空")
    private String appCode;

    /** 业务系统原始任务 ID */
    @NotBlank(message = "业务任务 ID 不能为空")
    private String bizTaskId;

    /** 业务类型 (如: LEAVE, EXPENSE) */
    private String bizType;

    /** 待办标题 */
    @NotBlank(message = "待办标题不能为空")
    private String title;

    /** 待办摘要 */
    private String summary;

    /** 处理人 ID */
    @NotBlank(message = "处理人 ID 不能为空")
    private String assigneeId;

    /** 处理人姓名 */
    private String assigneeName;

    /** 状态: PENDING/COMPLETED/CANCELED */
    private String status = "PENDING";

    /** 优先级: LOW/NORMAL/HIGH/URGENT */
    private String priority = "NORMAL";

    /** 业务详情跳转链接 */
    private String bizDetailUrl;

    /** 是否支持快捷审批 */
    private Boolean supportQuickApprove = false;

    /** 期望完成时间 */
    private LocalDateTime dueTime;

    /** 任务创建时间 */
    private LocalDateTime createTime;
}
