package com.ai.cloud.workflow.service.impl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.ai.cloud.common.core.response.EnhancedResult;
import com.ai.cloud.workflow.api.client.IRbacUserClient;
import com.ai.cloud.workflow.api.dto.ApprovalGroupCreateRequest;
import com.ai.cloud.workflow.api.dto.GroupMemberRequest;
import com.ai.cloud.workflow.api.dto.RbacUserDto;
import com.ai.cloud.workflow.api.dto.UserInfoDTO;
import com.ai.cloud.workflow.dao.entity.WfApprovalGroup;
import com.ai.cloud.workflow.dao.entity.WfGroupMembers;
import com.ai.cloud.workflow.dao.mapper.WfApprovalGroupMapper;
import com.ai.cloud.workflow.dao.mapper.WfGroupMembersMapper;
import com.ai.cloud.workflow.service.ApprovalGroupService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 审批组管理服务实现类 提供审批组 CRUD 及成员管理等业务逻辑
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ApprovalGroupServiceImpl extends ServiceImpl<WfApprovalGroupMapper, WfApprovalGroup>
        implements ApprovalGroupService {

    private final WfApprovalGroupMapper approvalGroupMapper;
    private final WfGroupMembersMapper groupMemberMapper;
    private final IRbacUserClient rbacUserClient;

    @Override
    @Transactional
    public Long createApprovalGroup(ApprovalGroupCreateRequest request) {
        // 验证审批组编码唯一性
        WfApprovalGroup existingGroup =
                approvalGroupMapper.selectByGroupCode(request.getGroupCode());
        if (existingGroup != null) {
            throw new RuntimeException("审批组编码已存在: " + request.getGroupCode());
        }

        // 创建审批组基本信息
        WfApprovalGroup group = new WfApprovalGroup();
        group.setGroupCode(request.getGroupCode());
        group.setGroupName(request.getGroupName());
        group.setGroupType(request.getGroupType());
        group.setConditionExpression(request.getConditionExpression());
        group.setAssignmentStrategy(request.getAssignmentStrategy());
        group.setMaxAssignees(request.getMaxAssignees());
        group.setMinAssignees(request.getMinAssignees());
        group.setStatus(request.getStatus());
        group.setDescription(request.getDescription());
        group.setTenantId(request.getTenantId());
        group.setCreateUserId(
                request.getCreatorId() != null ? request.getCreatorId().toString() : null);

        approvalGroupMapper.insert(group);

        // 批量添加审批组成员
        if (request.getMembers() != null && !request.getMembers().isEmpty()) {
            for (GroupMemberRequest memberRequest : request.getMembers()) {
                WfGroupMembers member = new WfGroupMembers();
                member.setGroupId(group.getId());
                member.setMemberType(memberRequest.getMemberType());
                member.setMemberId(memberRequest.getMemberId());
                member.setMemberValue(memberRequest.getMemberValue());
                member.setAssignmentOrder(memberRequest.getAssignmentOrder());
                member.setWeight(memberRequest.getWeight());
                member.setStatus(memberRequest.getStatus());
                member.setTenantId(request.getTenantId());
                member.setCreateUserId(
                        request.getCreatorId() != null ? request.getCreatorId().toString() : null);

                groupMemberMapper.insert(member);
            }
        }

        return group.getId();
    }

    @Override
    public List<UserInfoDTO> getDynamicApprovers(Long groupId, Map<String, Object> businessData) {
        // 获取审批组信息
        WfApprovalGroup group = approvalGroupMapper.selectById(groupId);
        if (group == null) {
            log.warn("审批组不存在, groupId={}", groupId);
            return List.of();
        }

        // 获取审批组成员列表
        List<WfGroupMembers> groupMembers = getGroupMembers(groupId);
        if (groupMembers == null || groupMembers.isEmpty()) {
            log.warn("审批组没有成员, groupId={}", groupId);
            return List.of();
        }

        // 过滤启用状态的成员，获取用户 ID 列表
        List<Long> memberIds =
                groupMembers.stream()
                        .filter(member -> member.getStatus() == 1)
                        .map(WfGroupMembers::getMemberId)
                        .collect(Collectors.toList());

        if (memberIds.isEmpty()) {
            log.warn("审批组没有启用的成员, groupId={}", groupId);
            return List.of();
        }

        // 通过 Feign 调用 RBAC 服务获取用户详细信息
        return getUserDetailsByIds(memberIds);
    }

    @Override
    public boolean updateGroupMembers(Long groupId, List<GroupMemberRequest> members) {
        // 删除原有的审批组成员
        removeGroupMembersByGroupId(groupId);

        // 批量插入新成员
        for (GroupMemberRequest memberRequest : members) {
            WfGroupMembers member = new WfGroupMembers();
            member.setGroupId(groupId);
            member.setMemberType(memberRequest.getMemberType());
            member.setMemberId(memberRequest.getMemberId());
            member.setMemberValue(memberRequest.getMemberValue());
            member.setAssignmentOrder(memberRequest.getAssignmentOrder());
            member.setWeight(memberRequest.getWeight());
            member.setStatus(memberRequest.getStatus());

            groupMemberMapper.insert(member);
        }

        return true;
    }

    @Override
    public List<WfApprovalGroup> getApprovalGroupsByCondition(
            String conditionExpression, Map<String, Object> businessData) {
        // 根据条件表达式获取符合条件的审批组
        return list();
    }

    @Override
    public List<WfGroupMembers> getGroupMembers(Long groupId) {
        return groupMemberMapper.selectByGroupId(groupId);
    }

    @Override
    public WfApprovalGroup getGroupById(Long groupId) {
        return approvalGroupMapper.selectById(groupId);
    }

    @Override
    public Integer getStatus(Long groupId) {
        WfApprovalGroup group = approvalGroupMapper.selectById(groupId);
        return group != null ? group.getStatus() : null;
    }

    @Override
    public List<WfApprovalGroup> getAllGroups() {
        return list();
    }

    @Override
    public boolean deleteGroup(Long groupId) {
        // 删除审批组成员
        groupMemberMapper.deleteByGroupId(groupId);
        // 删除审批组
        return removeById(groupId);
    }

    @Override
    public boolean addGroupMember(Long groupId, GroupMemberRequest request) {
        WfGroupMembers member = new WfGroupMembers();
        member.setGroupId(groupId);
        member.setMemberType(request.getMemberType());
        member.setMemberId(request.getMemberId());
        member.setMemberValue(request.getMemberValue());
        member.setAssignmentOrder(request.getAssignmentOrder());
        member.setWeight(request.getWeight());
        member.setStatus(request.getStatus());
        return groupMemberMapper.insert(member) > 0;
    }

    @Override
    public boolean removeGroupMember(Long groupId, Long memberId) {
        return groupMemberMapper.deleteById(memberId) > 0;
    }

    @Override
    public boolean updateGroup(Long groupId, ApprovalGroupCreateRequest request) {
        WfApprovalGroup group = approvalGroupMapper.selectById(groupId);
        if (group == null) {
            return false;
        }
        group.setGroupName(request.getGroupName());
        group.setGroupType(request.getGroupType());
        group.setConditionExpression(request.getConditionExpression());
        group.setAssignmentStrategy(request.getAssignmentStrategy());
        group.setMaxAssignees(request.getMaxAssignees());
        group.setMinAssignees(request.getMinAssignees());
        group.setStatus(request.getStatus());
        group.setDescription(request.getDescription());
        return updateById(group);
    }

    private void removeGroupMembersByGroupId(Long groupId) {
        groupMemberMapper.deleteByGroupId(groupId);
    }

    /** 通过 Feign 调用 RBAC 服务获取用户详细信息 */
    private List<UserInfoDTO> getUserDetailsByIds(List<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return List.of();
        }

        List<UserInfoDTO> result = new ArrayList<>();

        for (Long userId : userIds) {
            try {
                EnhancedResult<RbacUserDto> response = rbacUserClient.getUserById(userId);
                if (response != null && response.getCode() == 200 && response.getData() != null) {
                    RbacUserDto rbacUser = response.getData();
                    UserInfoDTO dto = new UserInfoDTO();
                    dto.setId(rbacUser.getId());
                    dto.setUsername(rbacUser.getUsername());
                    dto.setNickname(
                            rbacUser.getNickname() != null
                                    ? rbacUser.getNickname()
                                    : rbacUser.getUsername());
                    dto.setEmail(rbacUser.getEmail());
                    dto.setPhone(rbacUser.getPhone());
                    dto.setDeptId(rbacUser.getDepartmentId());
                    result.add(dto);
                } else {
                    log.warn("获取用户信息失败, userId={}, response={}", userId, response);
                }
            } catch (Exception e) {
                log.error("调用 RBAC 服务获取用户信息失败, userId={}", userId, e);
            }
        }

        return result;
    }

    @Override
    public List<String> getUserGroupIds(Long userId) {
        if (userId == null) return Collections.emptyList();

        QueryWrapper<WfGroupMembers> wrapper = new QueryWrapper<>();
        wrapper.eq("member_id", userId).eq("status", 1);

        List<WfGroupMembers> members = groupMemberMapper.selectList(wrapper);
        return members.stream()
                .map(m -> String.valueOf(m.getGroupId()))
                .collect(Collectors.toList());
    }

    @Override
    public String resolveGroupIdByNodeKey(String nodeKey, Map<String, Object> variables) {
        Object varGroupId = variables.get(nodeKey + "_groupId");
        if (varGroupId != null) {
            return String.valueOf(varGroupId);
        }
        // 兜底逻辑：可根据实际节点配置表扩展，此处返回 null 交由 BPMN 默认处理
        return null;
    }
}
