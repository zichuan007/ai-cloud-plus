package com.ai.cloud.wechat.oas.api.dto;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 微信公众号账号 DTO
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-11
 */
@Data
public class WechatAccountDto {

    /** 主键ID */
    private Long id;

    /** 微信 AppID */
    private String appId;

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

    /** 状态：0-禁用，1-正常，2-授权过期 */
    private Integer status;

    /** 授权到期时间 */
    private LocalDateTime authExpireTime;

    /** 剩余群发次数（服务号每月4次） */
    private Integer remainingQuota;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;
}
