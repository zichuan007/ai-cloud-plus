package com.ai.cloud.workflow.gateway.dto;

import lombok.Builder;
import lombok.Data;

/**
 * 流程定义详情 DTO 隔离 Flowable 原生类型，供业务层使用
 *
 * @author libin
 * @version V1.0
 * @since 2026-05-15
 */
@Data
@Builder
public class ProcessDefinitionDetail {

    /** 流程定义 ID */
    private String id;

    /** 流程定义 Key */
    private String key;

    /** 流程定义名称 */
    private String name;

    /** 版本号 */
    private Integer version;

    /** 分类 */
    private String category;

    /** 是否挂起 */
    private boolean suspended;

    /** 部署 ID */
    private String deploymentId;
}
