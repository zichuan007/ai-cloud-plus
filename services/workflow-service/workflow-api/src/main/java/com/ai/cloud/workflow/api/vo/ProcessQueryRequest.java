package com.ai.cloud.workflow.api.vo;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 流程查询请求对象
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProcessQueryRequest {

    private Integer pageNum = 1;

    private Integer pageSize = 10;

    private String status; // RUNNING, COMPLETED, SUSPENDED, TERMINATED

    private String processDefinitionKey;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private Long tenantId;
}
