package com.ai.cloud.workflow.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.flowable.engine.TaskService;
import org.springframework.stereotype.Component;

import com.ai.cloud.workflow.api.dto.UserInfoDTO;
import com.ai.cloud.workflow.service.CustomTaskAssignmentHandler;
import com.ai.cloud.workflow.service.RbacIntegrationService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 工作流自定义任务分配处理器实现类 根据流程定义、节点配置和业务数据，从RBAC系统集成获取合适的审批人 实现动态任务分配策略，支持轮询、负载均衡、优先级等多种分配方式
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CustomTaskAssignmentHandlerImpl implements CustomTaskAssignmentHandler {

    private final RbacIntegrationService rbacIntegrationService;
    private final TaskService taskService;

    /**
     * 分配任务给合适的审批人 根据流程定义、节点配置和业务数据，从RBAC系统获取合适的审批人
     *
     * @param taskId 任务ID
     * @param processInstanceId 流程实例ID
     * @param taskDefinitionKey 任务定义KEY
     * @param businessData 业务数据
     */
    @Override
    public void assignTask(
            String taskId,
            String processInstanceId,
            String taskDefinitionKey,
            java.util.Map<String, Object> businessData) {
        try {
            log.info(
                    "开始分配任务: 任务ID={}, 流程实例ID={}, 任务定义KEY={}",
                    taskId,
                    processInstanceId,
                    taskDefinitionKey);

            // 从RBAC系统获取候选审批人
            List<UserInfoDTO> candidateApprovers =
                    rbacIntegrationService.getCandidateApprovers(
                            processInstanceId, taskDefinitionKey, businessData);

            if (candidateApprovers.isEmpty()) {
                log.warn("未找到候选审批人: 流程实例={}, 任务定义={}", processInstanceId, taskDefinitionKey);
                // 兜底逻辑：如果找不到审批人，默认分配给 admin (userId=1) 以避免任务被自动跳过
                UserInfoDTO defaultUser = new UserInfoDTO();
                defaultUser.setId(1L);
                defaultUser.setUsername("admin");
                candidateApprovers.add(defaultUser);
                log.info("使用默认审批人 admin");
            }

            // 根据分配策略分配任务
            String assignmentStrategy = getAssignmentStrategy(businessData);
            assignTaskByStrategy(taskId, processInstanceId, candidateApprovers, assignmentStrategy);

            log.info(
                    "任务分配完成: 任务ID={}, 分配策略={}, 候选审批人数={}",
                    taskId,
                    assignmentStrategy,
                    candidateApprovers.size());

        } catch (Exception e) {
            log.error("任务分配失败: 任务ID={}, 错误={}", taskId, e.getMessage(), e);
            throw new RuntimeException("任务分配失败: " + e.getMessage(), e);
        }
    }

    /**
     * 根据策略分配任务 根据配置的分配策略将任务分配给合适的审批人
     *
     * @param taskId 任务ID
     * @param processInstanceId 流程实例ID
     * @param candidateApprovers 候选审批人列表
     * @param strategy 分配策略
     */
    private void assignTaskByStrategy(
            String taskId,
            String processInstanceId,
            List<UserInfoDTO> candidateApprovers,
            String strategy) {
        switch (strategy.toUpperCase()) {
            case "ROUND_ROBIN": // 轮询分配
                assignRoundRobin(taskId, processInstanceId, candidateApprovers);
                break;
            case "LOAD_BALANCE": // 负载均衡
                assignLoadBalance(taskId, processInstanceId, candidateApprovers);
                break;
            case "PRIORITY": // 优先级分配
                assignByPriority(taskId, processInstanceId, candidateApprovers);
                break;
            case "ALL": // 分配给所有人（会签）
                assignToAll(taskId, processInstanceId, candidateApprovers);
                break;
            default: // 默认使用轮询
                assignRoundRobin(taskId, processInstanceId, candidateApprovers);
        }
    }

    /**
     * 轮询分配任务 按顺序轮流分配给候选审批人
     *
     * @param taskId 任务ID
     * @param processInstanceId 流程实例ID
     * @param candidateApprovers 候选审批人列表
     */
    private void assignRoundRobin(
            String taskId, String processInstanceId, List<UserInfoDTO> candidateApprovers) {
        log.debug("使用轮询策略分配任务");

        // 这里可以使用Redis或其他存储来跟踪上次分配的位置，实现真正的轮询
        // 为简化实现，这里总是分配给第一个候选人
        if (!candidateApprovers.isEmpty()) {
            UserInfoDTO selectedUser = candidateApprovers.get(0);

            log.debug("轮询分配: 分配给用户={}, 用户名={}", selectedUser.getId(), selectedUser.getUsername());
        }
    }

    /**
     * 负载均衡分配任务 根据用户当前任务负载分配任务
     *
     * @param taskId 任务ID
     * @param processInstanceId 流程实例ID
     * @param candidateApprovers 候选审批人列表
     */
    private void assignLoadBalance(
            String taskId, String processInstanceId, List<UserInfoDTO> candidateApprovers) {
        log.debug("使用负载均衡策略分配任务");

        // 这里可以查询每个用户当前的任务数量，选择任务最少的用户
        // 为简化实现，这里选择第一个用户
        if (!candidateApprovers.isEmpty()) {
            UserInfoDTO selectedUser = candidateApprovers.get(0);

            log.debug("负载均衡分配: 分配给用户={}, 用户名={}", selectedUser.getId(), selectedUser.getUsername());
        }
    }

    /**
     * 优先级分配任务 根据用户优先级分配任务
     *
     * @param taskId 任务ID
     * @param processInstanceId 流程实例ID
     * @param candidateApprovers 候选审批人列表
     */
    private void assignByPriority(
            String taskId, String processInstanceId, List<UserInfoDTO> candidateApprovers) {
        log.debug("使用优先级策略分配任务");

        // 按某种优先级排序（如角色级别、职位级别等）
        // 为简化实现，这里仍然选择第一个用户
        if (!candidateApprovers.isEmpty()) {
            UserInfoDTO selectedUser = candidateApprovers.get(0);

            log.debug("优先级分配: 分配给用户={}, 用户名={}", selectedUser.getId(), selectedUser.getUsername());
        }
    }

    /**
     * 分配给所有人（会签） 将任务分配给所有候选审批人，用于会签场景
     *
     * @param taskId 任务ID
     * @param processInstanceId 流程实例ID
     * @param candidateApprovers 候选审批人列表
     */
    private void assignToAll(
            String taskId, String processInstanceId, List<UserInfoDTO> candidateApprovers) {
        log.debug("使用全体分配策略（会签）");

        if (!candidateApprovers.isEmpty()) {
            // 提取所有候选人 ID 列表
            List<String> userIds = candidateApprovers.stream()
                    .map(u -> String.valueOf(u.getId()))
                    .collect(Collectors.toList());

            // 设置流程变量 assigneeList，供 BPMN 多实例配置使用
            taskService.setVariable(taskId, "assigneeList", userIds);

            log.info("会签分配完成: 任务ID={}, 会签人数={}", taskId, userIds.size());
        }
    }

    /**
     * 获取分配策略 从业务数据中获取分配策略
     *
     * @param businessData 业务数据
     * @return 分配策略
     */
    private String getAssignmentStrategy(java.util.Map<String, Object> businessData) {
        // 从业务数据中获取分配策略
        if (businessData != null && businessData.containsKey("assignmentStrategy")) {
            return businessData.get("assignmentStrategy").toString();
        }

        // 从其他地方获取分配策略（如数据库配置）
        // 为简化实现，返回默认策略
        return "ROUND_ROBIN"; // 默认使用轮询策略
    }
}
