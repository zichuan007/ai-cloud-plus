package com.ai.cloud.wechat.oas.api.dto;

import javax.validation.constraints.Size;

import lombok.Data;

/**
 * 微信公众号账号更新 DTO
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-11
 */
@Data
public class WechatAccountUpdateDto {

    /** 公众号名称 */
    @Size(max = 64, message = "公众号名称不能超过64个字符")
    private String name;

    /** 账号类型：1-订阅号，2-服务号 */
    private Integer accountType;

    /** 状态：0-禁用，1-正常 */
    private Integer status;

    /** 备注 */
    @Size(max = 255, message = "备注不能超过255个字符")
    private String remark;
}
