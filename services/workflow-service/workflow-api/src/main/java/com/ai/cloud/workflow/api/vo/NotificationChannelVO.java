package com.ai.cloud.workflow.api.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 通知渠道值对象 用于返回通知渠道的基本信息。
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-18
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationChannelVO {

    /** 渠道代码 */
    private String code;

    /** 渠道名称 */
    private String name;

    /** 是否可用 */
    private Boolean available;
}
