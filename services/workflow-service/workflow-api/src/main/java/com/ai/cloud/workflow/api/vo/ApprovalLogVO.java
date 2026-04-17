package com.ai.cloud.workflow.api.vo;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 审批日志值对象
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-17 00:00
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApprovalLogVO {

    /** 审批任务唯一标识ID */
    private String taskId;

    /** 审批节点名称 */
    private String nodeName;

    /** 审批人用户ID */
    private Long approverId;

    /** 审批人姓名 */
    private String approverName;

    /** 审批动作 (APPROVE:通过 REJECT:驳回 REDIRECT:转办 DELEGATE:委托) */
    private String approvalAction;

    /** 审批意见/备注 */
    private String approvalComment;

    /** 审批操作时间 */
    private LocalDateTime approvalTime;

    /** 审批耗时(秒) */
    private Integer durationSeconds;
}
