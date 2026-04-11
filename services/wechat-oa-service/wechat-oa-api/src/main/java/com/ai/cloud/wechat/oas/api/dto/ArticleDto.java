package com.ai.cloud.wechat.oas.api.dto;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 图文文章 DTO
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-11
 */
@Data
public class ArticleDto {

    /** 主键ID */
    private Long id;

    /** 公众号ID */
    private Long accountId;

    /** 标题 */
    private String title;

    /** 作者 */
    private String author;

    /** 封面图 URL */
    private String coverImage;

    /** 摘要 */
    private String summary;

    /** 正文内容（HTML） */
    private String content;

    /** 阅读原文链接 */
    private String readMoreUrl;

    /** 状态：0-草稿，1-已发布，2-已删除 */
    private Integer status;

    /** 微信素材 media_id */
    private String mediaId;

    /** 是否打开评论：0-关闭，1-打开 */
    private Integer commentFlag;

    /** 发布时间 */
    private LocalDateTime publishTime;

    /** 阅读量 */
    private Integer readCount;

    /** 分享量 */
    private Integer shareCount;

    /** 收藏量 */
    private Integer favCount;

    /** 创建人 */
    private String createUserName;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;
}
