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
 * @since 2026-04-02 01:20
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserInfoDTO {

    private Long id;

    private String username;

    private String nickname;

    private String email;

    private String phone;

    private String avatar;

    private Integer gender;

    private Integer status;

    private Long deptId;
}
