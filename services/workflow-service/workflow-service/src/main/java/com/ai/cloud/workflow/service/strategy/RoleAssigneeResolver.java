package com.ai.cloud.workflow.service.strategy;

import java.util.Collections;
import java.util.List;

import org.springframework.stereotype.Component;

import com.alibaba.fastjson2.JSONObject;

import com.ai.cloud.workflow.api.client.IRbacUserClient;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 指定角色审批策略 通过 Feign 调用 RBAC 服务查询拥有指定角色的用户
 *
 * @author libin
 * @version V2.0.0
 * @since 2026-04-14
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RoleAssigneeResolver implements AssigneeResolver {

    private final IRbacUserClient rbacUserClient;

    @Override
    public String getType() {
        return "ROLE";
    }

    @Override
    public List<Long> resolve(JSONObject config, ProcessContext context) {
        if (config == null || !config.containsKey("roleIds")) {
            log.warn("角色策略配置缺失 roleIds 字段");
            return Collections.emptyList();
        }

        List<Long> roleIds = config.getJSONArray("roleIds").toJavaList(Long.class);
        try {
            // 调用 RBAC 服务查询角色下的用户
            com.ai.cloud.common.core.response.EnhancedResult<
                            List<com.ai.cloud.workflow.api.dto.RbacUserDto>>
                    response = rbacUserClient.getUsersByRoleIds(roleIds);
            if (response != null && response.getData() != null) {
                List<Long> userIds =
                        response.getData().stream()
                                .map(user -> Long.valueOf(user.getId()))
                                .distinct()
                                .collect(java.util.stream.Collectors.toList());
                log.debug("角色策略 [roleIds={}] 解析结果: {}", roleIds, userIds);
                return userIds;
            }
        } catch (Exception e) {
            log.error("角色策略解析失败: roleIds={}", roleIds, e);
        }

        return Collections.emptyList();
    }
}
