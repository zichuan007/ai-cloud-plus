package com.ai.cloud.wechat.oas.api.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

import lombok.Data;

/**
 * 自动回复规则创建 DTO
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-11
 */
@Data
public class AutoReplyRuleCreateDto {

    /** 公众号ID */
    @NotNull(message = "公众号ID不能为空")
    private Long accountId;

    /** 规则类型：1-关注回复，2-关键词回复，3-收到消息回复 */
    @NotNull(message = "规则类型不能为空")
    private Integer ruleType;

    /** 规则名称 */
    @NotBlank(message = "规则名称不能为空")
    @Size(max = 64, message = "规则名称不能超过64个字符")
    private String ruleName;

    /** 匹配模式：1-全匹配，2-半匹配 */
    private Integer matchMode;

    /** 关键词（JSON数组） */
    private String keywords;

    /** 回复类型：1-文本，2-图文，3-图片，4-视频，5-音乐 */
    @NotNull(message = "回复类型不能为空")
    private Integer replyType;

    /** 回复内容（JSON格式） */
    @NotBlank(message = "回复内容不能为空")
    private String replyContent;

    /** 优先级 */
    private Integer priority;

    /** 是否启用：0-禁用，1-启用 */
    private Integer enabled;

    /** 生效时间 */
    private String effectiveTime;

    /** 失效时间 */
    private String expireTime;

    /** 备注 */
    @Size(max = 255, message = "备注不能超过255个字符")
    private String remark;
}
