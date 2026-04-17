package com.ai.cloud.workflow.api.vo;

import java.util.Date;

import lombok.Data;

/**
 * 流程流转记录 VO (统一时间轴模式) 用于展示流程的完整流转轨迹，包含“已审批”和“待审批”节点。
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-17 00:00
 */
@Data
public class FlowNodeRecordVO {

    /** 节点 ID (对应 BPMN XML 中的 id) */
    private String nodeId;

    /** 节点名称 (如：部门经理审批) */
    private String nodeName;

    /** 操作人/待办人 ID */
    private String assigneeId;

    /** 操作人/待办人姓名 */
    private String assigneeName;

    /**
     * 动作类型
     *
     * <ul>
     *   <li><b>SUBMIT</b>: 发起申请 (通常对应 StartEvent)
     *   <li><b>APPROVE</b>: 审批通过
     *   <li><b>REJECT</b>: 审批驳回/拒绝
     *   <li><b>TRANSFER</b>: 转办/移交
     *   <li><b>PENDING</b>: 待审批 (仅用于 status=RUNNING 的记录)
     * </ul>
     */
    private String action;

    /** 审批意见/备注 */
    private String comment;

    /** 时间 (审批完成时间 或 任务到达时间) */
    private Date time;

    /**
     * 节点状态
     *
     * <ul>
     *   <li><b>COMPLETED</b>: 已完成 (历史节点，已有处理结果)
     *   <li><b>RUNNING</b>: 进行中/待处理 (当前节点，等待审批)
     * </ul>
     */
    private String status;
}
