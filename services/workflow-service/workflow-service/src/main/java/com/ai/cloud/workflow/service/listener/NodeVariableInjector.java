package com.ai.cloud.workflow.service.listener;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.ExecutionListener;
import org.springframework.stereotype.Component;

import com.ai.cloud.workflow.dao.entity.WfNodeAssigneeConfig;
import com.ai.cloud.workflow.dao.mapper.WfNodeAssigneeConfigMapper;
import com.ai.cloud.workflow.service.strategy.AssigneeStrategyFactory;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 节点变量注入监听器 (V3.0 架构核心)
 *
 * <p>职责： 1. 在节点启动 (Start) 时拦截流程 2. 从数据库读取当前节点的审批配置 3. 调用策略工厂解析审批人列表 4. 将 assigneeList 和 signType
 * 注入流程变量，驱动多实例引擎
 *
 * @author libin
 * @version V3.0.0
 * @since 2026-04-16
 */
@Slf4j
@Component("nodeVariableInjector")
@RequiredArgsConstructor
public class NodeVariableInjector implements ExecutionListener {

    private final WfNodeAssigneeConfigMapper configMapper;
    private final AssigneeStrategyFactory strategyFactory;

    @Override
    public void notify(DelegateExecution execution) {
        String nodeId = execution.getCurrentActivityId();
        String processDefKey = execution.getProcessDefinitionId().split(":")[0];

        log.info("[节点变量注入] 开始处理: processKey={}, nodeId={}", processDefKey, nodeId);

        try {
            // 1. 查询数据库配置
            WfNodeAssigneeConfig config = configMapper.selectByProcessNode(processDefKey, nodeId);
            if (config == null) {
                log.warn("[节点变量注入] 未找到节点配置: processKey={}, nodeId={}，跳过注入", processDefKey, nodeId);
                return;
            }

            // 2. 解析审批人列表 (调用策略工厂)
            List<Long> userIds = strategyFactory.resolve(config, execution);

            // 3. 类型转换 (Flowable 需要 List<String>)
            List<String> assigneeList =
                    userIds.stream().map(String::valueOf).collect(Collectors.toList());

            // 4. 防御性编程：空列表兜底 (默认转给发起人或管理员)
            if (assigneeList.isEmpty()) {
                log.warn("[节点变量注入] 节点 {} 解析出的审批人为空，使用默认兜底策略 (admin)", nodeId);
                assigneeList = Collections.singletonList("1"); // 默认给 admin
            }

            // 5. 注入流程变量 (覆盖全局变量，确保当前节点使用最新配置)
            execution.setVariable("assigneeList", assigneeList);
            execution.setVariable("signType", config.getSignType());

            log.info(
                    "[节点变量注入] 注入成功: nodeId={}, assignees={}, signType={}",
                    nodeId,
                    assigneeList,
                    config.getSignType());

        } catch (Exception e) {
            log.error("[节点变量注入] 处理异常: nodeId={}", nodeId, e);
            // 异常处理：注入空列表或默认值，避免流程卡死
            execution.setVariable("assigneeList", Collections.singletonList("1"));
            execution.setVariable("signType", "OR_SIGN");
        }
    }
}
