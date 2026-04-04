package com.ai.cloud.workflow.api.dto;

import java.util.List;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 审批组创建请求 DTO
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApprovalGroupCreateRequest {

    @NotBlank(message = "审批组编码不能为空")
    private String groupCode;

    @NotBlank(message = "审批组名称不能为空")
    private String groupName;

    private String groupType;

    private String conditionExpression;

    private String assignmentStrategy;

    private Integer maxAssignees;

    private Integer minAssignees;

    private Integer status;

    private String description;

    @NotNull(message = "审批组成员不能为空")
    private List<GroupMemberRequest> members;

    @NotNull(message = "租户ID不能为空")
    private Long tenantId;

    private Long creatorId;
}
