package com.ai.cloud.workflow.service.strategy;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson2.JSONObject;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;

/**
 * 审批人策略工厂 自动注册所有 AssigneeResolver 实现类，提供统一的解析入口
 *
 * @author libin
 * @version V2.0.0
 * @since 2026-04-14
 */
@Slf4j
@Service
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
     * 根据策略类型解析审批人列表
     *
     * @param type 策略类型
     * @param config 策略配置 JSON
     * @param context 流程上下文
     * @return 审批人用户 ID 列表（去重）
     */
    public List<Long> resolve(String type, JSONObject config, ProcessContext context) {
        AssigneeResolver resolver = registry.get(type);
        if (resolver == null) {
            log.error("不支持的审批人类型: {}, 已注册类型: {}", type, registry.keySet());
            throw new IllegalArgumentException("不支持的审批人类型: " + type);
        }

        List<Long> userIds = resolver.resolve(config, context);
        // 去重
        return userIds.stream().distinct().collect(Collectors.toList());
    }

    /** 获取所有已注册的策略类型 */
    public List<String> getRegisteredTypes() {
        return registry.keySet().stream().sorted().collect(Collectors.toList());
    }
}
