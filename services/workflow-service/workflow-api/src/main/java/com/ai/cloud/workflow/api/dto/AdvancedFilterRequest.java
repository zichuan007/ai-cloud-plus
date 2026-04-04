package com.ai.cloud.workflow.api.dto;

import java.util.List;

import com.ai.cloud.workflow.api.vo.QueryRequest;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * 高级筛选请求对象
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@EqualsAndHashCode(callSuper = true)
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class AdvancedFilterRequest extends QueryRequest {

    private String processDefinitionKey;

    private String businessKey;

    private String initiatorName;

    private String priority; // LOW, MEDIUM, HIGH, URGENT

    private String currentTaskName;

    private List<Long> approverIds;

    private String approvalAction; // APPROVE, REJECT, REDIRECT, DELEGATE
}
