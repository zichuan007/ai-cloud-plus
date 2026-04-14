package com.ai.cloud.workflow.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.ai.cloud.workflow.dao.entity.WfApprovalGroup;
import com.ai.cloud.workflow.dao.entity.WfGroupMember;
import com.ai.cloud.workflow.dao.mapper.WfApprovalGroupMapper;
import com.ai.cloud.workflow.dao.mapper.WfGroupMemberMapper;
import com.ai.cloud.workflow.service.ApprovalGroupService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 审批组服务实现
 *
 * @author libin
 * @version V2.0.0
 * @since 2026-04-14
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ApprovalGroupServiceImpl extends ServiceImpl<WfApprovalGroupMapper, WfApprovalGroup>
        implements ApprovalGroupService {

    private final WfApprovalGroupMapper groupMapper;
    private final WfGroupMemberMapper memberMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public WfApprovalGroup createGroup(WfApprovalGroup group) {
        groupMapper.insert(group);
        log.info("创建审批组: code={}, name={}", group.getGroupCode(), group.getGroupName());
        return group;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public WfApprovalGroup updateGroup(WfApprovalGroup group) {
        groupMapper.updateById(group);
        log.info("更新审批组: id={}", group.getId());
        return group;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteGroup(Long groupId) {
        groupMapper.deleteById(groupId);
        memberMapper.deleteByGroupId(groupId);
        log.info("删除审批组及成员: id={}", groupId);
    }

    @Override
    public WfApprovalGroup getGroupById(Long groupId) {
        return groupMapper.selectById(groupId);
    }

    @Override
    public List<WfApprovalGroup> listGroups(String keyword, Integer status) {
        LambdaQueryWrapper<WfApprovalGroup> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(WfApprovalGroup::getGroupName, keyword);
        }
        if (status != null) {
            wrapper.eq(WfApprovalGroup::getStatus, status);
        }
        wrapper.orderByDesc(WfApprovalGroup::getCreateTime);
        return list(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addMember(Long groupId, WfGroupMember member) {
        member.setGroupId(groupId);
        memberMapper.insert(member);
        log.info("添加组成员: groupId={}, memberId={}", groupId, member.getMemberId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchAddMembers(Long groupId, List<WfGroupMember> members) {
        for (WfGroupMember member : members) {
            member.setGroupId(groupId);
            memberMapper.insert(member);
        }
        log.info("批量添加组成员: groupId={}, 数量={}", groupId, members.size());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeMember(Long groupId, Long memberId) {
        LambdaQueryWrapper<WfGroupMember> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WfGroupMember::getGroupId, groupId).eq(WfGroupMember::getMemberId, memberId);
        memberMapper.delete(wrapper);
        log.info("移除组成员: groupId={}, memberId={}", groupId, memberId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchRemoveMembers(Long groupId, List<Long> memberIds) {
        LambdaQueryWrapper<WfGroupMember> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WfGroupMember::getGroupId, groupId).in(WfGroupMember::getMemberId, memberIds);
        memberMapper.delete(wrapper);
        log.info("批量移除组成员: groupId={}, 数量={}", groupId, memberIds.size());
    }

    @Override
    public List<WfGroupMember> listMembers(Long groupId) {
        return memberMapper.selectByGroupId(groupId);
    }

    @Override
    public List<Long> getGroupMemberIds(Long groupId) {
        List<WfGroupMember> members = memberMapper.selectByGroupId(groupId);
        return members.stream()
                .map(WfGroupMember::getMemberId)
                .distinct()
                .collect(Collectors.toList());
    }

    @Override
    public List<String> getUserGroupIds(Long userId) {
        // 查询用户所属的所有审批组 ID
        LambdaQueryWrapper<WfGroupMember> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WfGroupMember::getMemberId, userId)
                .eq(WfGroupMember::getMemberType, "USER")
                .eq(WfGroupMember::getStatus, 1);
        List<WfGroupMember> memberships = memberMapper.selectList(wrapper);

        return memberships.stream()
                .map(m -> String.valueOf(m.getGroupId()))
                .distinct()
                .collect(Collectors.toList());
    }
}
