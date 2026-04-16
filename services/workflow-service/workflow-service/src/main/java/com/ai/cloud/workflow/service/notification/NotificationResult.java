package com.ai.cloud.workflow.service.notification;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 通知发送结果
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-11
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationResult {

    /** 是否发送成功 */
    private Boolean success;

    /** 错误信息 */
    private String errorMessage;

    /** 第三方返回的原始响应 */
    private String rawResponse;

    /** 创建成功结果 */
    public static NotificationResult success() {
        return NotificationResult.builder().success(true).build();
    }

    /** 创建成功结果（带原始响应） */
    public static NotificationResult success(String rawResponse) {
        return NotificationResult.builder().success(true).rawResponse(rawResponse).build();
    }

    /** 创建失败结果 */
    public static NotificationResult failure(String errorMessage) {
        return NotificationResult.builder().success(false).errorMessage(errorMessage).build();
    }

    /** 兼容方法：判断是否成功 */
    public boolean isSuccess() {
        return success != null && success;
    }
}
