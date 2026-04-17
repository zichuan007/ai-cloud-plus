package com.ai.cloud.workflow.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户信息DTO - 用于工作流模块中传递用户信息
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-17 00:00
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserInfoDTO {

    /** 用户唯一标识ID */
    private Long id;

    /** 登录账号名称 */
    private String username;

    /** 用户显示昵称 */
    private String nickname;

    /** 电子邮箱地址 */
    private String email;

    /** 手机号码 */
    private String phone;

    /** 用户头像URL地址 */
    private String avatar;

    /** 性别 (0:未知 1:男 2:女) */
    private Integer gender;

    /** 账号状态 (0:禁用 1:启用) */
    private Integer status;

    /** 所属部门ID */
    private Long deptId;
}
