package com.ai.cloud.workflow.service.strategy;

import java.util.List;

import com.alibaba.fastjson2.JSONObject;

/**
 * 审批人解析策略接口 每种审批人类型实现此接口，负责将配置解析为具体的用户 ID 列表
 *
 * @author libin
 * @version V2.0.0
 * @since 2026-04-14
 */
public interface AssigneeResolver {

    /**
     * 支持的审批人类型
     *
     * @return 类型标识：USER, GROUP, ROLE, DEPT_LEADER, FORM_FIELD, STARTER自选
     */
    String getType();

    /**
     * 解析审批人列表
     *
     * @param config 策略配置 JSON
     * @param context 流程上下文
     * @return 审批人用户 ID 列表
     */
    List<Long> resolve(JSONObject config, ProcessContext context);
}
