package com.ai.cloud.workflow.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ai.cloud.common.core.response.EnhancedResult;
import com.ai.cloud.common.log.annotation.OperationLog;
import com.ai.cloud.workflow.dao.entity.WfNotifyConfig;
import com.ai.cloud.workflow.dao.mapper.WfNotifyConfigMapper;
import com.ai.cloud.workflow.service.NotificationDispatchService;
import com.ai.cloud.workflow.service.notification.NotificationChannel;
import com.ai.cloud.workflow.service.notification.NotificationResult;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 通知配置控制器
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-11
 */
@Slf4j
@RestController
@RequestMapping("/workflow/notification")
@RequiredArgsConstructor
public class NotificationConfigController {
    private final Map<String, NotificationChannel> channelMap;
    private final NotificationDispatchService dispatchService;
    private final Optional<WfNotifyConfigMapper> notifyConfigMapper;

    /**
     * 获取所有可用渠道列表
     *
     * @return EnhancedResult<List<Map<String, Object>>> 可用通知渠道列表，包含渠道代码、名称和可用状态
     * @author libin
     * @date 2026-04-17 00:00
     */
    @GetMapping("/channels")
    @OperationLog(
            module = "通知配置",
            type = OperationLog.OperationType.QUERY,
            description = "获取通知渠道列表")
    public EnhancedResult<List<Map<String, Object>>> getChannels() {
        List<Map<String, Object>> channels =
                channelMap.values().stream()
                        .map(
                                channel -> {
                                    Map<String, Object> map = new HashMap<>();
                                    map.put("code", channel.getChannelCode());
                                    map.put("name", getChannelName(channel.getChannelCode()));
                                    map.put("available", true);
                                    return map;
                                })
                        .collect(Collectors.toList());

        return EnhancedResult.success(channels);
    }

    /**
     * 测试渠道连接
     *
     * @param request 包含渠道代码和配置信息的请求体
     * @return EnhancedResult<String> 测试结果消息
     * @author libin
     * @date 2026-04-17 00:00
     */
    @PostMapping("/test-channel")
    @OperationLog(
            module = "通知配置",
            type = OperationLog.OperationType.OTHER,
            description = "测试通知渠道连接")
    public EnhancedResult<String> testChannel(@RequestBody Map<String, Object> request) {
        String channelCode = (String) request.get("channelCode");
        @SuppressWarnings("unchecked")
        Map<String, Object> config = (Map<String, Object>) request.get("config");

        NotificationChannel channel = channelMap.get(channelCode);
        if (channel == null) {
            return EnhancedResult.error("渠道不存在: " + channelCode);
        }

        boolean valid = channel.validateConfig(config);
        if (!valid) {
            return EnhancedResult.error("渠道配置不完整");
        }

        try {
            NotificationResult result = channel.send("test_user", "测试消息", "这是一条测试消息", config);
            return result.isSuccess()
                    ? EnhancedResult.success("连接测试成功")
                    : EnhancedResult.error("连接测试失败: " + result.getErrorMessage());
        } catch (Exception e) {
            log.error("连接测试异常", e);
            return EnhancedResult.error("连接测试异常");
        }
    }

    /**
     * 发送测试通知
     *
     * @param request 包含渠道列表和配置信息的请求体
     * @return EnhancedResult<String> 发送结果消息
     * @author libin
     * @date 2026-04-17 00:00
     */
    @PostMapping("/send-test")
    @OperationLog(module = "通知配置", type = OperationLog.OperationType.OTHER, description = "发送测试通知")
    public EnhancedResult<String> sendTestNotification(@RequestBody Map<String, Object> request) {
        @SuppressWarnings("unchecked")
        List<String> channels = (List<String>) request.get("channels");
        @SuppressWarnings("unchecked")
        Map<String, Map<String, Object>> configs =
                (Map<String, Map<String, Object>>) request.get("configs");

        dispatchService.dispatchNotification(
                "test_instance",
                null,
                "TEST",
                "test_user",
                "测试用户",
                "测试通知",
                "这是一条测试通知消息",
                channels,
                configs);

        return EnhancedResult.success("测试通知已发送");
    }

    private String getChannelName(String code) {
        if ("feishu".equals(code)) return "飞书";
        if ("dingtalk".equals(code)) return "钉钉";
        if ("wechat_work".equals(code)) return "企业微信";
        return code;
    }

    /**
     * 获取通知规则配置列表
     *
     * @return EnhancedResult<List<WfNotifyConfig>> 通知规则配置列表
     * @author libin
     * @date 2026-04-17 00:00
     */
    @GetMapping("/configs")
    @OperationLog(
            module = "通知配置",
            type = OperationLog.OperationType.QUERY,
            description = "获取通知规则列表")
    public EnhancedResult<List<WfNotifyConfig>> getNotifyConfigs() {
        if (notifyConfigMapper.isEmpty()) {
            return EnhancedResult.success(List.of());
        }
        List<WfNotifyConfig> configs = notifyConfigMapper.get().selectList(null);
        return EnhancedResult.success(configs);
    }

    /**
     * 保存通知规则配置
     *
     * @param configs 通知规则配置列表
     * @return EnhancedResult<Void> 保存结果
     * @author libin
     * @date 2026-04-17 00:00
     */
    @PostMapping("/configs")
    @OperationLog(module = "通知配置", type = OperationLog.OperationType.CREATE, description = "保存通知规则")
    public EnhancedResult<Void> saveNotifyConfig(@RequestBody List<WfNotifyConfig> configs) {
        if (notifyConfigMapper.isPresent()) {
            for (WfNotifyConfig config : configs) {
                if (config.getId() != null) {
                    notifyConfigMapper.get().updateById(config);
                } else {
                    notifyConfigMapper.get().insert(config);
                }
            }
        }
        return EnhancedResult.success(null);
    }

    /**
     * 删除通知规则配置
     *
     * @param id 通知规则配置ID
     * @return EnhancedResult<Void> 删除结果
     * @author libin
     * @date 2026-04-17 00:00
     */
    @DeleteMapping("/configs/{id}")
    @OperationLog(module = "通知配置", type = OperationLog.OperationType.DELETE, description = "删除通知规则")
    public EnhancedResult<Void> deleteNotifyConfig(@PathVariable Long id) {
        if (notifyConfigMapper.isPresent()) {
            notifyConfigMapper.get().deleteById(id);
        }
        return EnhancedResult.success(null);
    }
}
