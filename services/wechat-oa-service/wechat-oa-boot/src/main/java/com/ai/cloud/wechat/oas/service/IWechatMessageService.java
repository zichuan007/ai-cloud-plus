package com.ai.cloud.wechat.oas.service;

import java.util.Map;

/**
 * 微信消息处理服务接口
 *
 * @author libin
 * @version V1.0
 * @since 2026-05-14
 */
public interface IWechatMessageService {

    /**
     * 处理微信推送消息
     *
     * @param messageMap 解析后的消息Map
     * @return 回复XML
     * @author libin
     * @date 2026-05-14
     */
    String processMessage(Map<String, String> messageMap);
}
