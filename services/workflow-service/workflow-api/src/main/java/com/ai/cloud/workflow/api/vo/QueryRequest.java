package com.ai.cloud.workflow.api.vo;

import java.time.LocalDateTime;
import java.util.Map;

import javax.validation.constraints.Min;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * 通用查询请求对象
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class QueryRequest {

    @Min(value = 1, message = "页码必须大于等于1")
    private Integer pageNum = 1;

    @Min(value = 1, message = "页面大小必须大于等于1")
    private Integer pageSize = 10;

    private String sortBy;

    private String sortOrder = "DESC";

    private String keyword;

    private String status;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private Long creatorId;

    private Long tenantId;

    private Map<String, Object> extraParams;
}
