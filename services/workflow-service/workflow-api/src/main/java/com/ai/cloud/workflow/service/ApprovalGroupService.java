package com.ai.cloud.workflow.service;

import java.util.List;

import com.ai.cloud.workflow.dao.entity.WfApprovalGroup;
import com.ai.cloud.workflow.dao.entity.WfGroupMember;

/**
 * 审批组服务接口
 *
 * @author libin
 * @version V2.0.0
 * @since 2026-04-14
 */
public interface ApprovalGroupService {

    /** 创建审批组 */
    WfApprovalGroup createGroup(WfApprovalGroup group);

    /** 更新审批组 */
    WfApprovalGroup updateGroup(WfApprovalGroup group);

    /** 删除审批组 */
    void deleteGroup(Long groupId);

    /** 获取审批组详情 */
    WfApprovalGroup getGroupById(Long groupId);

    /** 获取审批组列表 */
    List<WfApprovalGroup> listGroups(String keyword, Integer status);

    /** 添加组成员 */
    void addMember(Long groupId, WfGroupMember member);

    /** 批量添加组成员 */
    void batchAddMembers(Long groupId, List<WfGroupMember> members);

    /** 移除组成员 */
    void removeMember(Long groupId, Long memberId);

    /** 批量移除组成员 */
    void batchRemoveMembers(Long groupId, List<Long> memberIds);

    /** 获取组成员列表 */
    List<WfGroupMember> listMembers(Long groupId);

    /** 获取组内审批人 ID 列表 */
    List<Long> getGroupMemberIds(Long groupId);

    /** 获取用户所属的审批组 ID 列表 用于查询组待办任务时，获取用户所在的所有组 */
    List<String> getUserGroupIds(Long userId);
}
