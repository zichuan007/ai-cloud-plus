package com.ai.cloud.wechat.oas.dao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import com.ai.cloud.common.core.entity.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 素材实体类
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-11
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("wechat_oa_material")
public class Material extends BaseEntity {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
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
}
