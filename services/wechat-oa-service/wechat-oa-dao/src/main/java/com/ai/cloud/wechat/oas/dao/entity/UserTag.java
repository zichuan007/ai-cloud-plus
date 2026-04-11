package com.ai.cloud.wechat.oas.dao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import com.ai.cloud.common.core.entity.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 用户标签实体类
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-11
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("wechat_oa_user_tag")
public class UserTag extends BaseEntity {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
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
}
