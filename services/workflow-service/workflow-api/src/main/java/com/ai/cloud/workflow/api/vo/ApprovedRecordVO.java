package com.ai.cloud.workflow.api.vo;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 已审批记录值对象
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-17 00:00
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApprovedRecordVO {

    /** 任务唯一标识ID */
    private String taskId;

    /** 流程实例唯一标识ID */
    private String processInstanceId;

    /** 流程定义标识Key */
    private String processDefinitionKey;

    /** 流程定义名称 */
    private String processDefinitionName;

    /** 审批节点名称 */
    private String nodeName;

    /** 流程发起人姓名 */
    private String initiatorName;

    /** 审批动作 (APPROVE:通过 REJECT:驳回 REDIRECT:转办 DELEGATE:委托) */
    private String approvalAction;

    /** 审批意见/备注 */
    private String approvalComment;

    /** 审批操作时间 */
    private LocalDateTime approvalTime;

    /** 审批耗时(秒) */
    private Integer durationSeconds;
}
