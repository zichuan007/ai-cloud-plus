package com.ai.cloud.workflow.service;

import java.util.List;
import java.util.Map;

import com.ai.cloud.workflow.api.dto.ApprovalGroupCreateRequest;
import com.ai.cloud.workflow.api.dto.GroupMemberRequest;
import com.ai.cloud.workflow.api.dto.UserInfoDTO;
import com.ai.cloud.workflow.dao.entity.WfApprovalGroup;
import com.ai.cloud.workflow.dao.entity.WfGroupMembers;

/**
 * 审批组服务接口 提供审批组相关业务逻辑
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
public interface ApprovalGroupService {

    /**
     * 创建审批组
     *
     * @param request 审批组创建请求
     * @return 审批组ID
     */
    Long createApprovalGroup(ApprovalGroupCreateRequest request);

    /**
     * 更新审批组
     *
     * @param groupId 审批组ID
     * @param request 审批组更新请求
     * @return 是否成功
     */
    boolean updateGroup(Long groupId, ApprovalGroupCreateRequest request);

    /**
     * 删除审批组
     *
     * @param groupId 审批组ID
     * @return 是否成功
     */
    boolean deleteGroup(Long groupId);

    /**
     * 获取审批组详情
     *
     * @param groupId 审批组ID
     * @return 审批组信息
     */
    WfApprovalGroup getGroupById(Long groupId);

    /**
     * 获取审批组状态
     *
     * @param groupId 审批组ID
     * @return 审批组状态
     */
    Integer getStatus(Long groupId);

    /**
     * 获取所有审批组列表
     *
     * @return 审批组列表
     */
    List<WfApprovalGroup> getAllGroups();

    /**
     * 添加审批组成员
     *
     * @param groupId 审批组ID
     * @param request 成员添加请求
     * @return 是否成功
     */
    boolean addGroupMember(Long groupId, GroupMemberRequest request);

    /**
     * 移除审批组成员
     *
     * @param groupId 审批组ID
     * @param memberId 成员ID
     * @return 是否成功
     */
    boolean removeGroupMember(Long groupId, Long memberId);

    /**
     * 获取动态审批人列表
     *
     * @param groupId 审批组ID
     * @param businessData 业务数据
     * @return 动态审批人列表
     */
    List<UserInfoDTO> getDynamicApprovers(Long groupId, Map<String, Object> businessData);

    /**
     * 获取审批组成员列表
     *
     * @param groupId 审批组ID
     * @return 成员列表
     */
    List<WfGroupMembers> getGroupMembers(Long groupId);

    /**
     * 更新审批组成员
     *
     * @param groupId 审批组ID
     * @param members 成员列表
     * @return 是否成功
     */
    boolean updateGroupMembers(Long groupId, List<GroupMemberRequest> members);

    /**
     * 根据条件获取审批组列表
     *
     * @param conditionExpression 条件表达式
     * @param businessData 业务数据
     * @return 审批组列表
     */
    List<WfApprovalGroup> getApprovalGroupsByCondition(
            String conditionExpression, Map<String, Object> businessData);

    /**
     * 获取用户所属的审批组 ID 列表
     *
     * @param userId 用户 ID
     * @return 审批组 ID 列表
     */
    List<String> getUserGroupIds(Long userId);

    /**
     * 根据节点 Key 动态解析审批组 ID
     *
     * @param nodeKey 节点 Key
     * @param variables 流程变量
     * @return 审批组 ID
     */
    String resolveGroupIdByNodeKey(String nodeKey, Map<String, Object> variables);
}
