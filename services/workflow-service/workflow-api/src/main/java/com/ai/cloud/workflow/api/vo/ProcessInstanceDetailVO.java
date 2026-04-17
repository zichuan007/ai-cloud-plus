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
 * @since 2026-04-17 00:00
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProcessInstanceDetailVO {

    /** 流程实例基本信息 */
    private ProcessInstanceVO processInstance;

    /** 审批日志记录列表 */
    private List<ApprovalLogVO> approvalLogs;
}
