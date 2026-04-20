package com.ai.cloud.rbac.api.dto;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;

import lombok.Data;

/**
 * 用户创建请求 DTO
 * 用于接收前端新增用户时的请求参数，隔离 API 契约与数据库实体
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-19
 */
@Data
public class UserCreateDTO {

    /** 用户名 */
    @NotBlank(message = "用户名不能为空")
    private String username;

    /** 昵称 */
    private String nickname;

    /** 初始密码（可选，不传则使用系统默认密码） */
    private String password;

    /** 邮箱 */
    @Email(message = "邮箱格式不正确")
    private String email;

    /** 手机号 */
    private String phone;

    /** 头像 */
    private String avatar;

    /** 性别：0-未知，1-男，2-女 */
    private Integer gender;

    /** 部门ID */
    private Long departmentId;

    /** 角色ID列表（逗号分隔） */
    private String roleIds;
}
