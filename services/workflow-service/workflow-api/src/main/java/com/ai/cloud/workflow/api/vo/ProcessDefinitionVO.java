package com.ai.cloud.workflow.api.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 流程定义值对象 用于返回流程定义的基本信息。
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-18
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProcessDefinitionVO {

    /** 流程定义ID */
    private String id;

    /** 流程定义名称 */
    private String name;

    /** 流程定义KEY */
    private String key;

    /** 流程定义版本 */
    private Integer version;

    /** 流程定义分类 */
    private String category;

    /** 流程定义描述 */
    private String description;
}
