package com.ai.cloud.workflow.api.dto;

import java.math.BigDecimal;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 审批组成员请求 DTO
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GroupMemberRequest {

    @NotBlank(message = "成员类型不能为空")
    private String memberType;

    @NotNull(message = "成员ID不能为空")
    private Long memberId;

    private String memberValue;

    private Integer assignmentOrder;

    private BigDecimal weight;

    private Integer status;
}
