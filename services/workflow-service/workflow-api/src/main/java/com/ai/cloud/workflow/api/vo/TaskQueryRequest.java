package com.ai.cloud.workflow.api.vo;

import lombok.Builder;
import lombok.Data;

/**
 * 任务查询请求对象 用于查询用户任务列表的相关参数
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Data
@Builder
public class TaskQueryRequest {

    /** 用户ID */
    private Long userId;

    /** 状态 */
    private String status;

    /** 流程定义KEY */
    private String processDefinitionKey;

    /** 租户ID */
    private Long tenantId;

    /** 页码 */
    private Integer pageNum;

    /** 页面大小 */
    private Integer pageSize;
}
