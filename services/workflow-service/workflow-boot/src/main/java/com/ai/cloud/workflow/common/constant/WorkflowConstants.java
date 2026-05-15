package com.ai.cloud.workflow.common.constant;

/**
 * 工作流常量类 集中管理流程变量名、节点 Key 等字符串常量，消除魔法值
 *
 * @author libin
 * @version V2.1.0
 * @since 2026-05-03
 */
public class WorkflowConstants {

    private WorkflowConstants() {}

    // ==================== Flowable 流程变量名 ====================

    /** 发起人 ID */
    public static final String VAR_INITIATOR_ID = "initiatorId";

    /** 发起人姓名 */
    public static final String VAR_INITIATOR_NAME = "initiatorName";

    /** 业务 Key */
    public static final String VAR_BUSINESS_KEY = "businessKey";

    /** 流程启动时间 */
    public static final String VAR_START_TIME = "startTime";

    /** 审批结果 (approve/reject) */
    public static final String VAR_RESULT = "result";

    /** 审批意见 */
    public static final String VAR_APPROVAL_COMMENT = "approvalComment";

    /** 审批动作 */
    public static final String VAR_APPROVAL_ACTION = "approvalAction";

    /** 会签当前计数 */
    public static final String VAR_COSIGNATURE_COUNT = "cosignature_count";

    /** 会签所需总数 */
    public static final String VAR_REQUIRED_SIGNATURES = "required_signatures";

    /** 会签是否完成 */
    public static final String VAR_COSIGNATURE_COMPLETE = "cosignature_complete";

    /** 动态加签人 ID */
    public static final String VAR_ASSIGNEE = "assignee";

    /** 驳回目标节点 */
    public static final String VAR_REJECT_TARGET_NODE = "reject_target_node";

    // ==================== 默认节点 Key ====================

    /** 发起人节点 Key (默认) */
    public static final String NODE_INITIATOR_REVIEW = "initiator_review";

    // ==================== 逻辑删除与状态标志 ====================

    /** 正常/未删除 */
    public static final int FLAG_NORMAL = 0;

    /** 删除/无效 */
    public static final int FLAG_DELETED = 1;

    /** 未读 */
    public static final int FLAG_UNREAD = 0;

    /** 已读 */
    public static final int FLAG_READ = 1;

    // ==================== 通知渠道 ====================

    /** 系统内部通知渠道 */
    public static final String CHANNEL_SYSTEM = "SYSTEM";
}
