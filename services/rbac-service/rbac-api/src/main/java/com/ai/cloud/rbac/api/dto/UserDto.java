package com.ai.cloud.rbac.api.dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.Data;

/**
 * 用户数据传输对象，用于向前端传输用户信息 不包含明文密码字段，以保护用户安全
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Data
public class UserDto {

    /** 主键ID */
    private Long id;

    /** 工号 */
    private String userNo;

    /** 用户名 */
    private String username;

    /** 加密后的密码（不直接返回给前端） */
    @JsonIgnore private String password;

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

    /** 部门ID */
    private Long departmentId;

    /** 角色ID（逗号分隔多个角色） */
    private String roleIds;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;

    /** 逻辑删除标识 */
    private Integer deleteFlag;
}
