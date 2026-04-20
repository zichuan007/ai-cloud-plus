package com.ai.cloud.rbac.dao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import com.ai.cloud.common.core.entity.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 系统操作日志实体类
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-17
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_operation_log")
public class SysOperationLog extends BaseEntity {

    /** 主键 ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 操作人 ID */
    private String userId;

    /** 操作人账号 */
    private String username;

    /** 操作模块 */
    private String module;

    /** 操作类型 */
    private String type;

    /** 操作描述 */
    private String description;

    /** 请求方法 */
    private String method;

    /** 请求 URL */
    private String requestUrl;

    /** 请求方式 (GET/POST) */
    private String requestMethod;

    /** 请求参数 */
    private String requestParams;

    /** 响应结果 */
    private String responseResult;

    /** 操作 IP */
    private String ip;

    /** 浏览器标识 */
    private String userAgent;

    /** 执行耗时 (ms) */
    private Long executeTime;

    /** 状态 (true 成功 false 失败) */
    private Boolean success;

    /** 异常信息 */
    private String exception;
}
