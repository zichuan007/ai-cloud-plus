package com.ai.cloud.rbac.dao.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import com.ai.cloud.common.core.entity.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 验证码实体类 对应数据库表 sys_verification_code
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_verification_code")
public class VerificationCode extends BaseEntity {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 邮箱地址 */
    private String email;

    /** 验证码 */
    private String code;

    /** 类型：FORGOT_PASSWORD(找回密码), REGISTER(注册), CHANGE_EMAIL(修改邮箱) */
    private String type;

    /** 是否已使用 */
    private Boolean used = false;

    /** 过期时间 */
    private LocalDateTime expireTime;

    /** 创建时间 */
    private LocalDateTime createTime;
}
