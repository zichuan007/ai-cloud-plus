package com.ai.cloud.workflow.listener;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.flowable.engine.HistoryService;
import org.flowable.engine.TaskService;
import org.flowable.identitylink.api.IdentityLink;
import org.flowable.identitylink.api.history.HistoricIdentityLink;
import org.flowable.task.api.history.HistoricTaskInstance;
import org.flowable.task.service.delegate.DelegateTask;
import org.flowable.task.service.delegate.TaskListener;
import org.springframework.stereotype.Component;

import com.ai.cloud.workflow.dao.entity.WfProcessApprovalRecords;
import com.ai.cloud.workflow.dao.mapper.WfProcessApprovalRecordsMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 连续相同审批组自动跳过监听器 支持单人审批与多人审批组场景。当相邻节点的候选人/候选组配置完全一致时，系统自动代为签收并完成。
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-11
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ConsecutiveNodeSkipListener implements TaskListener {

    private final HistoryService historyService;
    private final TaskService taskService;
    private final WfProcessApprovalRecordsMapper recordsMapper;

    @Override
    public void notify(DelegateTask delegateTask) {
        // 仅在任务创建时触发
        if (!EVENTNAME_CREATE.equals(delegateTask.getEventName())) {
            return;
        }

        String processInstanceId = delegateTask.getProcessInstanceId();

        try {
            // 1. 获取上一个已完成的任务
            List<HistoricTaskInstance> historyTasks =
                    historyService
                            .createHistoricTaskInstanceQuery()
                            .processInstanceId(processInstanceId)
                            .finished()
                            .orderByHistoricTaskInstanceEndTime()
                            .desc()
                            .listPage(0, 1);

            if (historyTasks.isEmpty()) {
                return;
            }

            HistoricTaskInstance lastTask = historyTasks.get(0);
            String lastAssignee = lastTask.getAssignee();

            if (lastAssignee == null) {
                return;
            }

            // 2. 提取上一个任务的候选人/组集合
            Set<String> prevCandidates = extractCandidateIdsFromHistory(lastTask.getId());

            // 3. 提取当前任务的候选人/组集合
            Set<String> currCandidates = extractCandidateIds(delegateTask);

            // 4. 判断审批组配置是否完全一致 (且非空)
            if (!currCandidates.isEmpty() && prevCandidates.equals(currCandidates)) {
                log.info(
                        "检测到相邻审批组配置一致 [{}]，自动跳过节点: {} -> {}",
                        prevCandidates,
                        lastTask.getName(),
                        delegateTask.getName());

                // 5. 代为签收并完成 (使用上一个人的身份)
                taskService.claim(delegateTask.getId(), lastAssignee);
                taskService.complete(delegateTask.getId());

                // 6. 记录跳过日志
                recordSkipLog(delegateTask, lastTask, lastAssignee);
            }
        } catch (Exception e) {
            log.error("连续节点跳过逻辑执行失败: taskId={}", delegateTask.getId(), e);
            // 不抛出异常，避免阻断正常流程
        }
    }

    /** 提取历史任务的候选人/组 ID 集合 */
    private Set<String> extractCandidateIdsFromHistory(String taskId) {
        List<HistoricIdentityLink> links = historyService.getHistoricIdentityLinksForTask(taskId);
        return links.stream()
                .filter(link -> "candidate".equals(link.getType()))
                .map(
                        link -> {
                            String userId = link.getUserId();
                            String groupId = link.getGroupId();
                            return userId != null
                                    ? userId
                                    : (groupId != null ? "GROUP:" + groupId : null);
                        })
                .filter(id -> id != null)
                .collect(Collectors.toSet());
    }

    /** 提取当前任务的候选人/组 ID 集合 */
    private Set<String> extractCandidateIds(DelegateTask task) {
        // 注意：DelegateTask 没有直接的 getIdentityLinks 方法，需要通过 TaskService 获取
        // 但在这里我们可能拿不到 TaskService 的完整上下文，或者可以直接用 task.getCandidates() 如果有暴露的话
        // 实际上 DelegateTask 接口通常包含 getCandidates() 方法
        Set<String> candidates = new HashSet<>();
        if (task.getCandidates() != null) {
            for (IdentityLink link : task.getCandidates()) {
                String userId = link.getUserId();
                String groupId = link.getGroupId();
                if (userId != null) {
                    candidates.add(userId);
                } else if (groupId != null) {
                    candidates.add("GROUP:" + groupId);
                }
            }
        }
        return candidates;
    }

    /** 记录自动跳过日志 */
    private void recordSkipLog(
            DelegateTask skippedTask, HistoricTaskInstance sourceTask, String approverId) {
        WfProcessApprovalRecords log = new WfProcessApprovalRecords();
        log.setTaskId(skippedTask.getId());
        log.setProcessInstanceId(skippedTask.getProcessInstanceId());
        log.setNodeName(skippedTask.getName());
        log.setNodeId(skippedTask.getTaskDefinitionKey());

        // 记录实际执行审批的人（即上一个人）
        try {
            log.setApproverId(Long.valueOf(approverId));
        } catch (NumberFormatException e) {
            log.setApproverId(0L);
        }
        log.setApproverName(approverId);

        log.setApprovalAction("AUTO_SKIP");
        log.setApprovalComment("因相邻审批组配置人员一致，系统自动合并审批通过");
        log.setApprovalTime(LocalDateTime.now());

        // 关联字段
        log.setIsAutoSkip(1);
        log.setSourceTaskId(sourceTask.getId());

        recordsMapper.insert(log);
    }
}
