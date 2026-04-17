package com.ai.cloud.workflow.api.vo;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 待审批任务值对象
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-17 00:00
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PendingApprovalVO {

    /** 任务唯一标识ID */
    private String taskId;

    /** 流程实例唯一标识ID */
    private String processInstanceId;

    /** 流程定义标识Key */
    private String processDefinitionKey;

    /** 流程定义名称 */
    private String processDefinitionName;

    /** 当前审批节点名称 */
    private String nodeName;

    /** 流程发起人姓名 */
    private String initiatorName;

    /** 任务创建时间 */
    private LocalDateTime createTime;

    /** 任务截止时间 */
    private LocalDateTime dueTime;

    /** 任务优先级 */
    private String priority;

    /** 业务数据摘要信息 */
    private String businessDataSummary;
}
