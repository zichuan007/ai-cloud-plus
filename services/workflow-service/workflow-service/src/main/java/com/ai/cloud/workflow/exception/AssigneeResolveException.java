package com.ai.cloud.workflow.exception;

/**
 * 审批人解析异常 当流程节点无法解析到有效审批人时抛出，阻断流程继续执行
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-20
 */
public class AssigneeResolveException extends RuntimeException {

    private final String nodeId;
    private final String assigneeType;

    public AssigneeResolveException(String nodeId, String assigneeType, String message) {
        super(message);
        this.nodeId = nodeId;
        this.assigneeType = assigneeType;
    }

    public String getNodeId() {
        return nodeId;
    }

    public String getAssigneeType() {
        return assigneeType;
    }
}
