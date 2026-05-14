package com.ai.cloud.rbac.config;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.stereotype.Component;

import com.alibaba.csp.sentinel.slots.block.RuleConstant;
import com.alibaba.csp.sentinel.slots.block.flow.FlowRule;
import com.alibaba.csp.sentinel.slots.block.flow.FlowRuleManager;

import lombok.extern.slf4j.Slf4j;

/**
 * Sentinel 规则配置 定义初始流控规则，实际生产环境建议通过 Sentinel 控制台动态配置
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-12
 */
@Slf4j
@Component
public class SentinelConfig {

    @PostConstruct
    public void initFlowRules() {
        List<FlowRule> rules = new ArrayList<>();

        // 1. 登录接口限流：QPS 不超过 50
        FlowRule loginRule = new FlowRule();
        loginRule.setResource("POST:/rbac/auth/login");
        loginRule.setGrade(RuleConstant.FLOW_GRADE_QPS);
        loginRule.setCount(50);
        rules.add(loginRule);

        // 2. 注册接口限流：QPS 不超过 20
        FlowRule registerRule = new FlowRule();
        registerRule.setResource("POST:/rbac/auth/register");
        registerRule.setGrade(RuleConstant.FLOW_GRADE_QPS);
        registerRule.setCount(20);
        rules.add(registerRule);

        FlowRuleManager.loadRules(rules);
        log.info("Sentinel 流控规则初始化完成");
    }
}
