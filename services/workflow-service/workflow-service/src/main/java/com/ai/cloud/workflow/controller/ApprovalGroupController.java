package com.ai.cloud.workflow.controller;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ai.cloud.common.core.response.EnhancedResult;
import com.ai.cloud.common.log.annotation.OperationLog;
import com.ai.cloud.workflow.dao.entity.WfApprovalGroup;
import com.ai.cloud.workflow.dao.entity.WfGroupMember;
import com.ai.cloud.workflow.service.ApprovalGroupService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 审批组管理控制器 (V2.0 重构版)
 *
 * @author libin
 * @version V2.0.0
 * @since 2026-04-14
 */
@Slf4j
@RestController
@RequestMapping("/workflow/approval-groups")
@RequiredArgsConstructor
public class ApprovalGroupController {

    private final ApprovalGroupService approvalGroupService;

    /** 创建审批组 */
    @PostMapping
    @OperationLog(module = "审批组管理", type = OperationLog.OperationType.CREATE, description = "创建审批组")
    public EnhancedResult<WfApprovalGroup> createGroup(@RequestBody WfApprovalGroup group) {
        return EnhancedResult.success(approvalGroupService.createGroup(group));
    }

    /** 更新审批组 */
    @PutMapping("/{groupId}")
    @OperationLog(module = "审批组管理", type = OperationLog.OperationType.UPDATE, description = "更新审批组")
    public EnhancedResult<WfApprovalGroup> updateGroup(
            @PathVariable Long groupId, @RequestBody WfApprovalGroup group) {
        group.setId(groupId);
        return EnhancedResult.success(approvalGroupService.updateGroup(group));
    }

    /** 删除审批组 */
    @DeleteMapping("/{groupId}")
    @OperationLog(module = "审批组管理", type = OperationLog.OperationType.DELETE, description = "删除审批组")
    public EnhancedResult<Void> deleteGroup(@PathVariable Long groupId) {
        approvalGroupService.deleteGroup(groupId);
        return EnhancedResult.success();
    }

    /** 获取审批组详情 */
    @GetMapping("/{groupId}")
    public EnhancedResult<WfApprovalGroup> getGroup(@PathVariable Long groupId) {
        WfApprovalGroup group = approvalGroupService.getGroupById(groupId);
        if (group == null) {
            return EnhancedResult.notFound("审批组不存在");
        }
        return EnhancedResult.success(group);
    }

    /** 获取审批组列表 */
    @GetMapping
    public EnhancedResult<List<WfApprovalGroup>> listGroups(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        return EnhancedResult.success(approvalGroupService.listGroups(keyword, status));
    }

    /** 添加组成员 */
    @PostMapping("/{groupId}/members")
    @OperationLog(module = "审批组管理", type = OperationLog.OperationType.CREATE, description = "添加组成员")
    public EnhancedResult<Void> addMember(
            @PathVariable Long groupId, @RequestBody WfGroupMember member) {
        approvalGroupService.addMember(groupId, member);
        return EnhancedResult.success();
    }

    /** 批量添加组成员 */
    @PostMapping("/{groupId}/members/batch")
    @OperationLog(
            module = "审批组管理",
            type = OperationLog.OperationType.CREATE,
            description = "批量添加组成员")
    public EnhancedResult<Void> batchAddMembers(
            @PathVariable Long groupId, @RequestBody List<WfGroupMember> members) {
        approvalGroupService.batchAddMembers(groupId, members);
        return EnhancedResult.success();
    }

    /** 移除组成员 */
    @DeleteMapping("/{groupId}/members/{memberId}")
    @OperationLog(module = "审批组管理", type = OperationLog.OperationType.DELETE, description = "移除组成员")
    public EnhancedResult<Void> removeMember(
            @PathVariable Long groupId, @PathVariable Long memberId) {
        approvalGroupService.removeMember(groupId, memberId);
        return EnhancedResult.success();
    }

    /** 批量移除组成员 */
    @DeleteMapping("/{groupId}/members")
    @OperationLog(
            module = "审批组管理",
            type = OperationLog.OperationType.DELETE,
            description = "批量移除组成员")
    public EnhancedResult<Void> batchRemoveMembers(
            @PathVariable Long groupId, @RequestBody List<Long> memberIds) {
        approvalGroupService.batchRemoveMembers(groupId, memberIds);
        return EnhancedResult.success();
    }

    /** 获取组成员列表 */
    @GetMapping("/{groupId}/members")
    public EnhancedResult<List<WfGroupMember>> getMembers(@PathVariable Long groupId) {
        return EnhancedResult.success(approvalGroupService.listMembers(groupId));
    }

    /** 获取组内审批人 ID 列表 */
    @GetMapping("/{groupId}/member-ids")
    public EnhancedResult<List<Long>> getMemberIds(@PathVariable Long groupId) {
        return EnhancedResult.success(approvalGroupService.getGroupMemberIds(groupId));
    }
}
