package com.ai.cloud.common.core.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

/**
 * 基础实体类，包含公共字段 所有实体类继承此类以获得统一的公共字段
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Data
public class BaseEntity {

    /**
     * 调用链追踪ID，用于全链路追踪
     */
    @TableField("trace_id")
    private String traceId;

    /**
     * 创建人ID
     */
    @TableField("created_by")
    private Long createdBy;

    /**
     * 创建人名称
     */
    @TableField("created_name")
    private String createdName;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdTime;

    /**
     * 更新人ID
     */
    @TableField("updated_by")
    private Long updatedBy;

    /**
     * 更新人名称
     */
    @TableField("updated_name")
    private String updatedName;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedTime;

    /**
     * 是否删除（逻辑删除）
     */
    @TableField(select = false)
    private Integer deleted;

}
