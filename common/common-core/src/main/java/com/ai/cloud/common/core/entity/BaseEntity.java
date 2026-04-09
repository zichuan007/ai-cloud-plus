package com.ai.cloud.common.core.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.Version;
import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

/**
 * 基础实体类，包含公共审计字段. 所有实体类继承此类以获得统一的公共字段，符合企业级数据库规范.
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Data
public class BaseEntity {

    /** 调用链追踪ID，用于全链路追踪 */
    @TableField("trace_id")
    private String traceId;

    /** 创建用户ID */
    @TableField("create_user_id")
    private String createUserId;

    /** 创建用户工号 */
    @TableField("create_user_no")
    private String createUserNo;

    /** 创建用户姓名 */
    @TableField("create_user_name")
    private String createUserName;

    /** 创建时间 */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /** 更新用户ID */
    @TableField("update_user_id")
    private String updateUserId;

    /** 更新用户工号 */
    @TableField("update_user_no")
    private String updateUserNo;

    /** 更新用户姓名 */
    @TableField("update_user_name")
    private String updateUserName;

    /** 更新时间 */
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    /** 逻辑删除标识：0-未删除，1-已删除 */
    @TableField("delete_flag")
    private Integer deleteFlag;

    /** 数据状态：0-无效，1-有效 */
    @TableField("valid_status")
    private Integer validStatus;

    /** 备注 */
    @TableField("remark")
    private String remark;

    /** 数据版本号（乐观锁） */
    @Version
    @TableField("data_version")
    private Integer dataVersion;
}
