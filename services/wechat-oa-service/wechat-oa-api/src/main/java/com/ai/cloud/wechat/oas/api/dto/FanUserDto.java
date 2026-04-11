package com.ai.cloud.wechat.oas.api.dto;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 粉丝用户 DTO
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-11
 */
@Data
public class FanUserDto {

    /** 主键ID */
    private Long id;

    /** 公众号ID */
    private Long accountId;

    /** 微信 OpenID */
    private String openId;

    /** 微信 UnionID */
    private String unionId;

    /** 昵称 */
    private String nickname;

    /** 头像 URL */
    private String headImgUrl;

    /** 性别：0-未知，1-男，2-女 */
    private Integer sex;

    /** 国家 */
    private String country;

    /** 省份 */
    private String province;

    /** 城市 */
    private String city;

    /** 语言 */
    private String language;

    /** 关注状态：0-已取消关注，1-已关注 */
    private Integer subscribeStatus;

    /** 关注时间 */
    private LocalDateTime subscribeTime;

    /** 取消关注时间 */
    private LocalDateTime unsubscribeTime;

    /** 标签ID列表（逗号分隔） */
    private String tagIds;

    /** 标签名称列表（逗号分隔） */
    private String tagNames;

    /** 是否黑名单：0-否，1-是 */
    private Integer blacklist;

    /** 最后互动时间 */
    private LocalDateTime lastInteractTime;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;
}
