package com.ai.cloud.workflow.service.strategy;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import javax.annotation.PostConstruct;

import org.flowable.engine.delegate.DelegateExecution;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson2.JSONObject;

import com.ai.cloud.workflow.dao.entity.WfNodeAssigneeConfig;

import lombok.extern.slf4j.Slf4j;

/**
 * 审批人策略工厂 自动注册所有 AssigneeResolver 实现类，提供统一的解析入口
 *
 * @author libin
 * @version V3.0.0
 * @since 2026-04-14
 */
@Service
@Slf4j
public class AssigneeStrategyFactory {
    @Autowired private List<AssigneeResolver> resolvers;

    private final Map<String, AssigneeResolver> registry = new ConcurrentHashMap<>();

    @PostConstruct
    public void init() {
        for (AssigneeResolver resolver : resolvers) {
            registry.put(resolver.getType(), resolver);
            log.info("注册审批人策略: {}", resolver.getType());
        }
        log.info("审批人策略工厂初始化完成，已注册 {} 个策略", registry.size());
    }

    /**
     * 根据配置解析审批人列表 (V3.0 适配 ExecutionListener)
     *
     * @param config 数据库配置实体
     * @param execution 流程执行上下文
     * @return 审批人用户 ID 列表（去重）
     */
    public List<Long> resolve(WfNodeAssigneeConfig config, DelegateExecution execution) {
        if (config == null) {
            log.warn("审批配置为空，返回空列表");
            return Collections.emptyList();
        }

        String type = config.getAssigneeType();
        AssigneeResolver resolver = registry.get(type);
        if (resolver == null) {
            log.error("不支持的审批人类型: {}, 已注册类型: {}", type, registry.keySet());
            return Collections.emptyList();
        }

        try {
            // 解析 JSON 配置
            JSONObject jsonConfig = JSONObject.parseObject(config.getAssigneeConfig());

            // 构建上下文 (从 execution 中获取变量)
            ProcessContext context = new ProcessContext();
            context.setProcessInstanceId(execution.getProcessInstanceId());
            context.setStarterId(getStarterId(execution));

            // 调用策略
            List<Long> userIds = resolver.resolve(jsonConfig, context);

            // 去重
            return userIds.stream().distinct().collect(Collectors.toList());
        } catch (Exception e) {
            log.error("审批策略解析失败: type={}", type, e);
            return Collections.emptyList();
        }
    }

    /** 从流程变量中获取发起人 ID */
    private Long getStarterId(DelegateExecution execution) {
        Object starterId = execution.getVariable("initiatorId");
        if (starterId != null) {
            try {
                return Long.valueOf(starterId.toString());
            } catch (NumberFormatException e) {
                log.warn("发起人 ID 格式错误: {}", starterId);
            }
        }
        return null;
    }

    /** 获取所有已注册的策略类型 */
    public List<String> getRegisteredTypes() {
        return registry.keySet().stream().sorted().collect(Collectors.toList());
    }

    /** 获取指定类型的审批人解析器 */
    public AssigneeResolver getResolver(String type) {
        AssigneeResolver resolver = registry.get(type);
        if (resolver == null) {
            throw new IllegalArgumentException("不支持的审批人类型: " + type);
        }
        return resolver;
    }
}
