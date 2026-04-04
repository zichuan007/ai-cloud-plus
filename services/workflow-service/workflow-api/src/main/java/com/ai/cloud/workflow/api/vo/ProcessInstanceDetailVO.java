package com.ai.cloud.workflow.api.vo;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 流程实例详情值对象
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProcessInstanceDetailVO {

    private ProcessInstanceVO processInstance;

    private List<ApprovalLogVO> approvalLogs;
}
