package com.ai.cloud.common.core.entity;

import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** 通用用户信息实体. 用于在不同服务间传递用户信息，避免循环依赖 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 用户ID */
    private Long id;

    /** 用户名 */
    private String username;

    /** 用户昵称 */
    private String nickname;

    /** 用户邮箱 */
    private String email;

    /** 用户手机号 */
    private String phone;

    /** 用户角色列表（逗号分隔） */
    private String roles;

    /** 租户ID */
    private Long tenantId;
}
