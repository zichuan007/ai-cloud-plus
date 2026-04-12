package com.ai.cloud.workflow.api.vo;

import javax.validation.constraints.NotBlank;

import lombok.Data;

/**
 * 流程模型创建请求 DTO
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-12
 */
@Data
public class ProcessModelCreateRequest {

    /** 模型名称 */
    @NotBlank(message = "模型名称不能为空")
    private String name;

    /** 模型KEY */
    @NotBlank(message = "模型KEY不能为空")
    private String key;

    /** 模型分类 */
    private String category;

    /** 模型描述 */
    private String description;
}
