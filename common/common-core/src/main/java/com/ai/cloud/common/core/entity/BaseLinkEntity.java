package com.ai.cloud.common.core.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

/**
 * 关联表轻量基类，仅包含最小审计字段集. 适用于 sys_user_role、sys_role_menu、sys_role_dept 等纯关联表.
 *
 * @author libin
 * @version V1.0
 * @since 2026-05-14
 */
@Data
public class BaseLinkEntity {

    /** 创建时间 */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
