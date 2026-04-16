package com.ai.cloud.workflow.service.strategy;

import java.util.Collections;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.alibaba.fastjson2.JSONObject;

import lombok.RequiredArgsConstructor;

/**
 * 指定人员审批策略 直接从配置中读取 userIds 列表
 *
 * @author libin
 * @version V2.0.0
 * @since 2026-04-14
 */
@Component
@RequiredArgsConstructor
public class UserAssigneeResolver implements AssigneeResolver {

    private static final Logger log = LoggerFactory.getLogger(UserAssigneeResolver.class);

    @Override
    public String getType() {
        return "USER";
    }

    @Override
    public List<Long> resolve(JSONObject config, ProcessContext context) {
        if (config == null || !config.containsKey("userIds")) {
            log.warn("指定人员策略配置缺失 userIds 字段");
            return Collections.emptyList();
        }
        List<Long> userIds = config.getJSONArray("userIds").toJavaList(Long.class);
        log.debug("指定人员策略解析结果: {}", userIds);
        return userIds;
    }
}
