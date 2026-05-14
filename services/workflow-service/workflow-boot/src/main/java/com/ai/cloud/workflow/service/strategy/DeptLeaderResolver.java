package com.ai.cloud.workflow.service.strategy;

import java.util.Collections;
import java.util.List;

import org.springframework.stereotype.Component;

import com.alibaba.fastjson2.JSONObject;

import com.ai.cloud.workflow.api.client.IRbacUserClient;
import com.ai.cloud.workflow.api.dto.RbacUserDto;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 部门主管审批策略 根据发起人部门，递归查找指定层级的主管
 *
 * @author libin
 * @version V2.0.0
 * @since 2026-04-14
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DeptLeaderResolver implements AssigneeResolver {

    private final IRbacUserClient rbacUserClient;

    @Override
    public String getType() {
        return "DEPT_LEADER";
    }

    @Override
    public List<Long> resolve(JSONObject config, ProcessContext context) {
        if (context.getStarterId() == null) {
            log.warn("部门主管策略：流程上下文中缺少发起人 ID");
            return Collections.emptyList();
        }

        int level = config != null && config.containsKey("level") ? config.getIntValue("level") : 1;

        try {
            // 调用 RBAC 服务查询部门主管
            com.ai.cloud.common.core.response.EnhancedResult<RbacUserDto> response =
                    rbacUserClient.getDeptLeader(context.getStarterId(), level);
            if (response != null && response.getData() != null) {
                RbacUserDto leader = response.getData();
                List<Long> userIds = Collections.singletonList(Long.valueOf(leader.getId()));
                log.debug(
                        "部门主管策略 [starterId={}, level={}] 解析结果: {}",
                        context.getStarterId(),
                        level,
                        userIds);
                return userIds;
            }
        } catch (Exception e) {
            log.error("部门主管策略解析失败: starterId={}, level={}", context.getStarterId(), level, e);
        }

        return Collections.emptyList();
    }
}
