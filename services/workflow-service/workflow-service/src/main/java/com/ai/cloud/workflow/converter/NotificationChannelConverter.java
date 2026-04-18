package com.ai.cloud.workflow.converter;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.ai.cloud.workflow.api.vo.NotificationChannelVO;
import com.ai.cloud.workflow.service.notification.NotificationChannel;

/**
 * 通知渠道转换器 负责 NotificationChannel 与 NotificationChannelVO 之间的转换。
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-18
 */
@Component
public class NotificationChannelConverter {

    /**
     * 将 NotificationChannel 转换为 NotificationChannelVO
     *
     * @param channel 通知渠道接口
     * @return NotificationChannelVO 通知渠道值对象
     */
    public NotificationChannelVO toVO(NotificationChannel channel) {
        if (channel == null) {
            return null;
        }

        return NotificationChannelVO.builder()
                .code(channel.getChannelCode())
                .name(getChannelName(channel.getChannelCode()))
                .available(true)
                .build();
    }

    /**
     * 将 NotificationChannel 列表转换为 NotificationChannelVO 列表
     *
     * @param channels 通知渠道接口列表
     * @return NotificationChannelVO 通知渠道值对象列表
     */
    public List<NotificationChannelVO> toVOList(List<NotificationChannel> channels) {
        if (channels == null || channels.isEmpty()) {
            return Collections.emptyList();
        }

        return channels.stream()
                .map(this::toVO)
                .collect(Collectors.toList());
    }

    /**
     * 根据渠道代码获取渠道名称
     *
     * @param code 渠道代码
     * @return 渠道名称
     */
    private String getChannelName(String code) {
        if ("feishu".equals(code)) {
            return "飞书";
        }
        if ("dingtalk".equals(code)) {
            return "钉钉";
        }
        if ("wechat_work".equals(code)) {
            return "企业微信";
        }
        return code;
    }
}
