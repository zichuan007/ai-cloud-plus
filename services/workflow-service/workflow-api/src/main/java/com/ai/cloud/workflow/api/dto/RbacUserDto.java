package com.ai.cloud.workflow.api.dto;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * RBAC 用户 DTO 用于接收 RBAC 服务返回的用户信息
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-11
 */
@Data
public class RbacUserDto {

    /** 主键 ID */
    private Long id;

    /** 工号 */
    private String userNo;

    /** 用户名 */
    private String username;

    /** 昵称 */
    private String nickname;

    /** 邮箱 */
    private String email;

    /** 手机号 */
    private String phone;

    /** 头像 */
    private String avatar;

    /** 性别：0-未知，1-男，2-女 */
    private Integer gender;

    /** 状态：0-禁用，1-启用 */
    private Integer status;

    /** 部门 ID */
    private Long departmentId;

    /** 角色 ID（逗号分隔） */
    private String roleIds;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;

    /** 逻辑删除标识 */
    private Integer deleteFlag;
}
