package com.ai.cloud.wechat.oas.api.dto;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 用户标签 DTO
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-11
 */
@Data
public class UserTagDto {

    /** 主键ID */
    private Long id;

    /** 公众号ID */
    private Long accountId;

    /** 标签类型：1-手动标签，2-规则标签 */
    private Integer tagType;

    /** 标签名称 */
    private String name;

    /** 规则表达式（规则标签） */
    private String ruleExpression;

    /** 微信标签ID */
    private Long wechatTagId;

    /** 用户数量 */
    private Integer userCount;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;
}
