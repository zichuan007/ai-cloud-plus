package com.ai.cloud.workflow.api.vo;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 统一待办任务视图 VO 融合内部 (Flowable) 与外部 (第三方系统) 任务
 *
 * @author libin
 * @version V2.1.0
 * @since 2026-05-04
 */
@Data
public class UnifiedTaskVO {

    /** 任务 ID (内部为 Flowable TaskId，外部为 bizTaskId) */
    private String taskId;

    /** 来源类型: INTERNAL / EXTERNAL */
    private String sourceType;

    /** 来源应用编码 (仅外部任务有效，如 OA, ERP) */
    private String appCode;

    /** 业务类型 (如 LEAVE, EXPENSE) */
    private String bizType;

    /** 待办标题 */
    private String title;

    /** 待办摘要 */
    private String summary;

    /** 处理人 ID */
    private String assigneeId;

    /** 处理人姓名 */
    private String assigneeName;

    /** 状态: PENDING / COMPLETED / CANCELED */
    private String status;

    /** 优先级: LOW / NORMAL / HIGH / URGENT */
    private String priority;

    /** 业务详情跳转链接 */
    private String bizDetailUrl;

    /** 期望完成时间 */
    private LocalDateTime dueTime;

    /** 创建时间 */
    private LocalDateTime createTime;
}
