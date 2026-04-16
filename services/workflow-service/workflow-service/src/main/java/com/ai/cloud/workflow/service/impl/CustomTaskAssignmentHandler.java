package com.ai.cloud.workflow.service.impl;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.task.service.delegate.DelegateTask;
import org.flowable.task.service.delegate.TaskListener;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson2.JSONObject;

import com.ai.cloud.workflow.dao.entity.WfNodeAssigneeConfig;
import com.ai.cloud.workflow.dao.mapper.WfNodeAssigneeConfigMapper;
import com.ai.cloud.workflow.service.strategy.AssigneeStrategyFactory;
import com.ai.cloud.workflow.service.strategy.ProcessContext;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 自定义任务分配处理器 (V2.0 重构版) 基于策略模式 + 工厂模式，实现灵活的审批人动态解析 通过 BpmnParseHandler 全局注入到所有 UserTask 的 create 事件
 *
 * @author libin
 * @version V2.0.0
 * @since 2026-04-14
 */
@Slf4j
@Service("customTaskAssignmentHandler")
@RequiredArgsConstructor
public class CustomTaskAssignmentHandler implements TaskListener {

    private final WfNodeAssigneeConfigMapper configMapper;
    private final AssigneeStrategyFactory strategyFactory;
    private final TaskService taskService;
    private final RuntimeService runtimeService;

    @Override
    public void notify(DelegateTask delegateTask) {
        try {
            String processDefId = delegateTask.getProcessDefinitionId();
            String processDefKey = processDefId.split(":")[0];
            String nodeId = delegateTask.getTaskDefinitionKey();
            String processInstanceId = delegateTask.getProcessInstanceId();

            log.info("开始分配任务: 流程={}, 节点={}, 任务ID={}", processDefKey, nodeId, delegateTask.getId());

            // 1. 获取节点审批人配置
            WfNodeAssigneeConfig config = configMapper.selectByProcessNode(processDefKey, nodeId);
            if (config == null) {
                log.warn("节点 [{}] 未配置审批人策略，使用 BPMN 默认配置", nodeId);
                return;
            }

            // 2. 构建流程上下文
            ProcessContext context = buildContext(delegateTask, config);

            // 3. 策略解析审批人 (使用新的 resolve 方法签名)
            // 注意：AssigneeStrategyFactory.resolve 现在需要 config 和 execution
            // 但这里是 TaskListener，不是 ExecutionListener，所以需要适配
            List<Long> userIds = resolveAssignees(config, delegateTask);

            // 4. 空值容灾处理
            if (userIds == null || userIds.isEmpty()) {
                log.warn("节点 [{}] 未解析到审批人，执行空处理策略: {}", nodeId, config.getEmptyHandler());
                handleEmptyAssignees(delegateTask, config.getEmptyHandler());
                return;
            }

            // 5. 设置流程变量，供 BPMN 多实例配置使用
            List<String> userIdStrs =
                    userIds.stream().map(String::valueOf).collect(Collectors.toList());
            runtimeService.setVariable(processInstanceId, "assigneeList", userIdStrs);
            runtimeService.setVariable(processInstanceId, "signType", config.getSignType());

            log.info(
                    "任务分配完成: 节点={}, 审批人类型={}, 审批人={}, 审批方式={}",
                    nodeId,
                    config.getAssigneeType(),
                    userIdStrs,
                    config.getSignType());

        } catch (Exception e) {
            log.error("任务分配失败: 任务ID={}, 错误={}", delegateTask.getId(), e.getMessage(), e);
            // 降级处理：分配给系统管理员 (userId=1)
            try {
                taskService.addCandidateUser(delegateTask.getId(), "1");
                log.warn("已降级分配给系统管理员");
            } catch (Exception ex) {
                log.error("降级分配也失败", ex);
            }
        }
    }

    /** 构建流程上下文 */
    private ProcessContext buildContext(DelegateTask task, WfNodeAssigneeConfig config) {
        Map<String, Object> variables = task.getVariables();
        Long starterId = getLongVariable(variables, "initiatorId");
        String starterName = getStringVariable(variables, "initiatorName");
        Long starterDeptId = getLongVariable(variables, "initiatorDeptId");

        return ProcessContext.builder()
                .processInstanceId(task.getProcessInstanceId())
                .processDefKey(task.getProcessDefinitionId().split(":")[0])
                .nodeId(task.getTaskDefinitionKey())
                .starterId(starterId)
                .starterName(starterName)
                .starterDeptId(starterDeptId)
                .variables(variables)
                .tenantId(config.getTenantId())
                .build();
    }

    /** 解析审批人列表 (适配 TaskListener 上下文) */
    private List<Long> resolveAssignees(WfNodeAssigneeConfig config, DelegateTask delegateTask) {
        // 使用策略工厂解析
        // 注意：这里需要适配 DelegateTask 到 DelegateExecution
        // 由于 AssigneeStrategyFactory.resolve 需要 DelegateExecution，我们使用简化的解析方式
        try {
            JSONObject assigneeConfig = parseJson(config.getAssigneeConfig());
            ProcessContext context = buildContext(delegateTask, config);

            // 直接调用策略解析
            String type = config.getAssigneeType();
            return strategyFactory.getResolver(type).resolve(assigneeConfig, context);
        } catch (Exception e) {
            log.error("审批人解析失败: 节点={}, 类型={}", config.getNodeId(), config.getAssigneeType(), e);
            return java.util.Collections.emptyList();
        }
    }

    /** 空值容灾处理 */
    private void handleEmptyAssignees(DelegateTask task, String handler) {
        String taskId = task.getId();
        switch (handler != null ? handler : "TO_ADMIN") {
            case "TO_ADMIN":
                taskService.addCandidateUser(taskId, "1");
                log.info("空处理：转交系统管理员");
                break;
            case "SKIP":
                taskService.complete(taskId);
                log.info("空处理：自动跳过节点");
                break;
            case "REJECT":
                String rejectStarterId = getStringVariable(task.getVariables(), "initiatorId");
                if (rejectStarterId != null && !rejectStarterId.isEmpty()) {
                    taskService.addCandidateUser(taskId, rejectStarterId);
                    log.info("空处理：驳回至发起人，发起人ID={}", rejectStarterId);
                } else {
                    taskService.addCandidateUser(taskId, "1");
                    log.warn("空处理：未找到发起人ID，默认转交管理员");
                }
                break;
            case "TO_INITIATOR":
                String starterId = getStringVariable(task.getVariables(), "initiatorId");
                if (starterId != null) {
                    taskService.addCandidateUser(taskId, starterId);
                    log.info("空处理：转交发起人");
                } else {
                    taskService.addCandidateUser(taskId, "1");
                }
                break;
            default:
                taskService.addCandidateUser(taskId, "1");
                log.warn("空处理：未知策略 {}，默认转交管理员", handler);
        }
    }

    private JSONObject parseJson(String jsonStr) {
        if (jsonStr == null || jsonStr.trim().isEmpty()) {
            return new JSONObject();
        }
        try {
            return JSONObject.parseObject(jsonStr);
        } catch (Exception e) {
            log.error("解析 assignee_config JSON 失败: {}", jsonStr, e);
            return new JSONObject();
        }
    }

    private Long getLongVariable(Map<String, Object> variables, String key) {
        Object val = variables.get(key);
        if (val == null) return null;
        if (val instanceof Long) return (Long) val;
        try {
            return Long.valueOf(val.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String getStringVariable(Map<String, Object> variables, String key) {
        Object val = variables.get(key);
        return val != null ? val.toString() : null;
    }
}
