package com.ai.cloud.wechat.oas.dao.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import com.ai.cloud.common.core.entity.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 微信公众号账号实体类
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-11
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("wechat_oa_account")
public class WechatAccount extends BaseEntity {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 微信 AppID */
    private String appId;

    /** 微信 AppSecret（加密存储） */
    private String appSecret;

    /** 公众号名称 */
    private String name;

    /** 公众号头像 URL */
    private String avatar;

    /** 账号类型：1-订阅号，2-服务号 */
    private Integer accountType;

    /** 认证类型：0-未认证，1-已认证 */
    private Integer certificationType;

    /** 原始ID */
    private String originalId;

    /** 主体名称 */
    private String principalName;

    /** 二维码 URL */
    private String qrCodeUrl;

    /** access_token（加密存储） */
    private String accessToken;

    /** access_token 过期时间 */
    private LocalDateTime tokenExpireTime;

    /** 状态：0-禁用，1-正常，2-授权过期 */
    private Integer status;

    /** 授权到期时间 */
    private LocalDateTime authExpireTime;

    /** 剩余群发次数 */
    private Integer remainingQuota;
}
