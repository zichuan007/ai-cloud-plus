package com.ai.cloud.workflow.util;

import java.util.HashMap;
import java.util.Map;

import org.flowable.task.api.Task;

import com.ai.cloud.workflow.gateway.ProcessEngineGateway;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 会签任务处理器 封装会签任务的核心逻辑，避免在多个 Service 中重复实现
 *
 * @author libin
 * @version V2.0 (Gateway 重构版)
 * @since 2026-04-12
 */
@Slf4j
@RequiredArgsConstructor
public class CosignatureHandler {

    private final ProcessEngineGateway gateway;

    /**
     * 处理会签任务 记录当前审批人的会签状态，并在达到会签要求时完成任务
     *
     * @param task 当前任务
     * @param approverId 审批人ID
     * @param comment 审批意见
     * @param variables 流程变量（由调用方准备，会在此方法中添加会签相关变量）
     * @return 会签结果
     */
    public CosignatureResult process(
            Task task, Long approverId, String comment, Map<String, Object> variables) {

        String executionId = task.getExecutionId();

        // 获取并更新会签审批人列表
        String cosignatureApprovals =
                (String)
                        gateway.getProcessVariable(
                                task.getProcessInstanceId(), "cosignature_approvals");
        if (cosignatureApprovals == null) {
            cosignatureApprovals = "";
        }
        cosignatureApprovals += approverId + ",";
        gateway.setProcessVariable(
                task.getProcessInstanceId(), "cosignature_approvals", cosignatureApprovals);

        // 获取并更新会签计数
        Integer cosignatureCount =
                (Integer)
                        gateway.getProcessVariable(
                                task.getProcessInstanceId(), "cosignature_count");
        if (cosignatureCount == null) {
            cosignatureCount = 1;
        } else {
            cosignatureCount++;
        }
        gateway.setProcessVariable(
                task.getProcessInstanceId(), "cosignature_count", cosignatureCount);

        // 获取所需会签数
        Integer requiredSignatures =
                (Integer)
                        gateway.getProcessVariable(
                                task.getProcessInstanceId(), "required_signatures");
        if (requiredSignatures == null) {
            requiredSignatures = 1;
        }

        log.info("会签进度: 任务ID={}, 当前{}/总共{}", task.getId(), cosignatureCount, requiredSignatures);

        boolean isComplete = cosignatureCount >= requiredSignatures;

        if (isComplete) {
            variables.put("cosignature_complete", true);
            variables.put("result", "pass");
            variables.put("approvalComment", comment);
            variables.put("approvalAction", "APPROVE");

            gateway.completeTask(task.getId(), variables);
            log.info("会签任务完成: 任务ID={}, 总共{}个审批人", task.getId(), cosignatureCount);
        } else {
            log.info(
                    "会签任务待续: 任务ID={}, 还需要{}个审批人",
                    task.getId(),
                    requiredSignatures - cosignatureCount);
        }

        return new CosignatureResult(isComplete, cosignatureCount, requiredSignatures);
    }

    /**
     * 构建会签专用的流程变量
     *
     * @param approverId 审批人ID
     * @param comment 审批意见
     * @return 会签变量映射
     */
    public static Map<String, Object> buildCosignatureVariables(Long approverId, String comment) {
        Map<String, Object> variables = new HashMap<>();
        variables.put("result", "pass");
        variables.put("approvalComment", comment);
        variables.put("approvalAction", "COSIGNATURE");
        return variables;
    }

    /** 会签结果 */
    public static class CosignatureResult {
        private final boolean complete;
        private final int currentCount;
        private final int requiredCount;

        public CosignatureResult(boolean complete, int currentCount, int requiredCount) {
            this.complete = complete;
            this.currentCount = currentCount;
            this.requiredCount = requiredCount;
        }

        public boolean isComplete() {
            return complete;
        }

        public int getCurrentCount() {
            return currentCount;
        }

        public int getRequiredCount() {
            return requiredCount;
        }

        public int getRemainingCount() {
            return requiredCount - currentCount;
        }
    }
}
