package com.ai.cloud.wechat.oas.dao.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import com.ai.cloud.common.core.entity.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 自动回复规则实体类
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-11
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("wechat_oa_auto_reply_rule")
public class AutoReplyRule extends BaseEntity {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 公众号ID */
    private Long accountId;

    /** 规则类型：1-关注回复，2-关键词回复，3-收到消息回复 */
    private Integer ruleType;

    /** 规则名称 */
    private String ruleName;

    /** 匹配模式：1-全匹配，2-半匹配 */
    private Integer matchMode;

    /** 关键词（JSON数组） */
    private String keywords;

    /** 回复类型：1-文本，2-图文，3-图片，4-视频，5-音乐 */
    private Integer replyType;

    /** 回复内容（JSON格式） */
    private String replyContent;

    /** 优先级（数字越小优先级越高） */
    private Integer priority;

    /** 是否启用：0-禁用，1-启用 */
    private Integer enabled;

    /** 生效时间 */
    private LocalDateTime effectiveTime;

    /** 失效时间 */
    private LocalDateTime expireTime;
}
