package com.ai.cloud.wechat.oas.dao.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import com.ai.cloud.common.core.entity.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 图文文章实体类
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-11
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("wechat_oa_article")
public class Article extends BaseEntity {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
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
}
