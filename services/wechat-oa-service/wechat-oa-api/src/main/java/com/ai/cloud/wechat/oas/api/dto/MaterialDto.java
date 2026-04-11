package com.ai.cloud.wechat.oas.api.dto;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 素材 DTO
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-11
 */
@Data
public class MaterialDto {

    /** 主键ID */
    private Long id;

    /** 公众号ID */
    private Long accountId;

    /** 素材类型：1-图片，2-语音，3-视频，4-缩略图 */
    private Integer type;

    /** 素材名称 */
    private String name;

    /** 文件 URL（本地存储） */
    private String fileUrl;

    /** 微信 media_id */
    private String mediaId;

    /** 微信 URL */
    private String wechatUrl;

    /** 文件大小（字节） */
    private Long fileSize;

    /** 文件类型（MIME） */
    private String contentType;

    /** 是否永久素材：0-临时，1-永久 */
    private Integer isPermanent;

    /** 分类/文件夹 */
    private String category;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;
}
