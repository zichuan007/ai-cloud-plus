package com.ai.cloud.wechat.oas.dao.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import com.ai.cloud.common.core.entity.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 粉丝用户实体类
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-11
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("wechat_oa_fan_user")
public class FanUser extends BaseEntity {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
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

    /** 是否黑名单：0-否，1-是 */
    private Integer blacklist;

    /** 最后互动时间 */
    private LocalDateTime lastInteractTime;
}
