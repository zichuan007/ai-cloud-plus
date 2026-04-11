package com.ai.cloud.workflow.controller;

import java.util.List;

import javax.validation.Valid;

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
import com.ai.cloud.workflow.api.dto.ApprovalGroupCreateRequest;
import com.ai.cloud.workflow.api.dto.GroupMemberRequest;
import com.ai.cloud.workflow.api.dto.UserInfoDTO;
import com.ai.cloud.workflow.dao.entity.WfApprovalGroup;
import com.ai.cloud.workflow.dao.entity.WfGroupMembers;
import com.ai.cloud.workflow.service.ApprovalGroupService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 审批组管理控制器
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-11
 */
@Slf4j
@RestController
@RequestMapping("/workflow/approval-groups")
@RequiredArgsConstructor
public class ApprovalGroupController {

    private final ApprovalGroupService approvalGroupService;

    /** 创建审批组 */
    @PostMapping
    @OperationLog(
            module = "审批组管理",
            type = OperationLog.OperationType.CREATE,
            description = "创建审批组",
            recordParams = true)
    public EnhancedResult<Long> createGroup(
            @Valid @RequestBody ApprovalGroupCreateRequest request) {
        try {
            Long groupId = approvalGroupService.createApprovalGroup(request);
            return EnhancedResult.success(groupId);
        } catch (Exception e) {
            log.error("创建审批组失败", e);
            return EnhancedResult.error("创建审批组失败: " + e.getMessage());
        }
    }

    /** 更新审批组 */
    @PutMapping("/{groupId}")
    @OperationLog(
            module = "审批组管理",
            type = OperationLog.OperationType.UPDATE,
            description = "更新审批组",
            recordParams = true)
    public EnhancedResult<String> updateGroup(
            @PathVariable Long groupId, @RequestBody ApprovalGroupCreateRequest request) {
        try {
            boolean result = approvalGroupService.updateGroup(groupId, request);
            return result ? EnhancedResult.success("更新成功") : EnhancedResult.error("更新失败");
        } catch (Exception e) {
            log.error("更新审批组失败", e);
            return EnhancedResult.error("更新审批组失败: " + e.getMessage());
        }
    }

    /** 删除审批组 */
    @DeleteMapping("/{groupId}")
    @OperationLog(module = "审批组管理", type = OperationLog.OperationType.DELETE, description = "删除审批组")
    public EnhancedResult<String> deleteGroup(@PathVariable Long groupId) {
        try {
            boolean result = approvalGroupService.deleteGroup(groupId);
            return result ? EnhancedResult.success("删除成功") : EnhancedResult.error("删除失败");
        } catch (Exception e) {
            log.error("删除审批组失败", e);
            return EnhancedResult.error("删除审批组失败: " + e.getMessage());
        }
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

    /** 获取所有审批组列表 */
    @GetMapping
    @OperationLog(
            module = "审批组管理",
            type = OperationLog.OperationType.QUERY,
            description = "获取审批组列表")
    public EnhancedResult<List<WfApprovalGroup>> listGroups(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer status) {
        List<WfApprovalGroup> groups = approvalGroupService.getAllGroups();

        // 过滤
        if (name != null && !name.isEmpty()) {
            groups =
                    groups.stream()
                            .filter(
                                    g ->
                                            g.getGroupName() != null
                                                    && g.getGroupName().contains(name))
                            .collect(java.util.stream.Collectors.toList());
        }
        if (status != null) {
            groups =
                    groups.stream()
                            .filter(g -> g.getStatus().equals(status))
                            .collect(java.util.stream.Collectors.toList());
        }
        return EnhancedResult.success(groups);
    }

    /** 添加审批组成员 */
    @PostMapping("/{groupId}/members")
    @OperationLog(
            module = "审批组管理",
            type = OperationLog.OperationType.CREATE,
            description = "添加审批组成员",
            recordParams = true)
    public EnhancedResult<String> addMember(
            @PathVariable Long groupId, @Valid @RequestBody GroupMemberRequest request) {
        try {
            boolean result = approvalGroupService.addGroupMember(groupId, request);
            return result ? EnhancedResult.success("添加成员成功") : EnhancedResult.error("添加成员失败");
        } catch (Exception e) {
            log.error("添加审批组成员失败", e);
            return EnhancedResult.error("添加成员失败: " + e.getMessage());
        }
    }

    /** 批量添加审批组成员 */
    @PostMapping("/{groupId}/members/batch")
    @OperationLog(
            module = "审批组管理",
            type = OperationLog.OperationType.CREATE,
            description = "批量添加审批组成员",
            recordParams = true)
    public EnhancedResult<String> addMembersBatch(
            @PathVariable Long groupId, @RequestBody List<GroupMemberRequest> members) {
        try {
            boolean result = approvalGroupService.updateGroupMembers(groupId, members);
            return result ? EnhancedResult.success("批量添加成功") : EnhancedResult.error("批量添加失败");
        } catch (Exception e) {
            log.error("批量添加审批组成员失败", e);
            return EnhancedResult.error("批量添加失败: " + e.getMessage());
        }
    }

    /** 移除审批组成员 */
    @DeleteMapping("/{groupId}/members/{memberId}")
    @OperationLog(
            module = "审批组管理",
            type = OperationLog.OperationType.DELETE,
            description = "移除审批组成员")
    public EnhancedResult<String> removeMember(
            @PathVariable Long groupId, @PathVariable Long memberId) {
        try {
            boolean result = approvalGroupService.removeGroupMember(groupId, memberId);
            return result ? EnhancedResult.success("移除成员成功") : EnhancedResult.error("移除成员失败");
        } catch (Exception e) {
            log.error("移除审批组成员失败", e);
            return EnhancedResult.error("移除成员失败: " + e.getMessage());
        }
    }

    /** 批量移除审批组成员 */
    @DeleteMapping("/{groupId}/members")
    @OperationLog(
            module = "审批组管理",
            type = OperationLog.OperationType.DELETE,
            description = "批量移除审批组成员")
    public EnhancedResult<String> removeMembersBatch(
            @PathVariable Long groupId, @RequestBody List<Long> memberIds) {
        try {
            int successCount = 0;
            for (Long memberId : memberIds) {
                if (approvalGroupService.removeGroupMember(groupId, memberId)) {
                    successCount++;
                }
            }
            return EnhancedResult.success("成功移除 " + successCount + " 个成员");
        } catch (Exception e) {
            log.error("批量移除审批组成员失败", e);
            return EnhancedResult.error("批量移除失败: " + e.getMessage());
        }
    }

    /** 获取审批组成员列表 */
    @GetMapping("/{groupId}/members")
    public EnhancedResult<List<WfGroupMembers>> getMembers(@PathVariable Long groupId) {
        List<WfGroupMembers> members = approvalGroupService.getGroupMembers(groupId);
        return EnhancedResult.success(members);
    }

    /** 获取动态审批人列表 */
    @GetMapping("/{groupId}/approvers")
    public EnhancedResult<List<UserInfoDTO>> getDynamicApprovers(
            @PathVariable Long groupId, @RequestParam(required = false) String businessData) {
        try {
            java.util.Map<String, Object> data = new java.util.HashMap<>();
            if (businessData != null) {
                com.fasterxml.jackson.databind.ObjectMapper mapper =
                        new com.fasterxml.jackson.databind.ObjectMapper();
                data = mapper.readValue(businessData, java.util.Map.class);
            }
            List<UserInfoDTO> approvers = approvalGroupService.getDynamicApprovers(groupId, data);
            return EnhancedResult.success(approvers);
        } catch (Exception e) {
            log.error("获取动态审批人失败", e);
            return EnhancedResult.error("获取动态审批人失败: " + e.getMessage());
        }
    }
}
