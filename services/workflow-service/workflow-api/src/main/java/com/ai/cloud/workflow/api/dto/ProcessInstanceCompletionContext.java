package com.ai.cloud.workflow.api.dto;

import java.time.LocalDateTime;

import lombok.Builder;
import lombok.Data;

/**
 * 流程实例完成上下文对象 用于更新流程实例完成状态的相关信息
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Data
@Builder
public class ProcessInstanceCompletionContext {

    /** 流程实例ID */
    private String processInstanceId;

    /** 结束时间 */
    private LocalDateTime endTime;

    /** 完成结果 */
    private String completionResult;

    /** 完成备注 */
    private String completionRemark;
}
