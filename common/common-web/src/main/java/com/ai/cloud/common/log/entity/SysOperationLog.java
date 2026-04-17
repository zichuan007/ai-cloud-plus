package com.ai.cloud.common.log.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

/**
 * 系统操作日志实体类
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-17
 */
@Data
@TableName("sys_operation_log")
public class SysOperationLog {

    /** 主键 ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 链路追踪 ID */
    private String traceId;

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

    /** 状态 (1 成功 0 失败) */
    private Boolean success;

    /** 异常信息 */
    private String exception;

    // ================= 审计字段 (AGENTS.md 强制要求) =================

    /** 创建人 ID */
    private String createUserId;

    /** 创建人工号 */
    private String createUserNo;

    /** 创建人姓名 */
    private String createUserName;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新人 ID */
    private String updateUserId;

    /** 更新人工号 */
    private String updateUserNo;

    /** 更新人姓名 */
    private String updateUserName;

    /** 更新时间 */
    private LocalDateTime updateTime;

    /** 逻辑删除 (0/1) */
    private Integer deleteFlag;

    /** 数据状态 (0/1) */
    private Integer validStatus;

    /** 备注 */
    private String remark;

    /** 乐观锁版本号 */
    private Integer dataVersion;
}
