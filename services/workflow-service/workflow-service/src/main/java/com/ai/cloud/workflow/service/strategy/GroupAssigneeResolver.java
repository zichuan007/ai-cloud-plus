package com.ai.cloud.workflow.service.strategy;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.alibaba.fastjson2.JSONObject;

import com.ai.cloud.workflow.dao.entity.WfGroupMember;
import com.ai.cloud.workflow.dao.mapper.WfGroupMemberMapper;

import lombok.RequiredArgsConstructor;

/**
 * 审批组策略 从 wf_approval_group 和 wf_group_member 表查询组成员
 *
 * @author libin
 * @version V2.0.0
 * @since 2026-04-14
 */
@Component
@RequiredArgsConstructor
public class GroupAssigneeResolver implements AssigneeResolver {

    private static final Logger log = LoggerFactory.getLogger(GroupAssigneeResolver.class);

    private final WfGroupMemberMapper groupMemberMapper;

    @Override
    public String getType() {
        return "GROUP";
    }

    @Override
    public List<Long> resolve(JSONObject config, ProcessContext context) {
        if (config == null || !config.containsKey("groupId")) {
            log.warn("审批组策略配置缺失 groupId 字段");
            return Collections.emptyList();
        }

        Long groupId = config.getLong("groupId");
        List<WfGroupMember> members = groupMemberMapper.selectByGroupId(groupId);

        if (members == null || members.isEmpty()) {
            log.warn("审批组 [{}] 无有效成员", groupId);
            return Collections.emptyList();
        }

        List<Long> userIds =
                members.stream()
                        .map(WfGroupMember::getMemberId)
                        .distinct()
                        .collect(Collectors.toList());

        log.debug("审批组策略 [groupId={}] 解析结果: {}", groupId, userIds);
        return userIds;
    }
}
