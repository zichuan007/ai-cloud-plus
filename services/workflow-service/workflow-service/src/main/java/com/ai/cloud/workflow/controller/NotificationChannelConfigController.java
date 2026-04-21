package com.ai.cloud.workflow.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.alibaba.fastjson2.JSON;

import com.ai.cloud.common.core.enums.ChannelEnum;
import com.ai.cloud.common.core.response.EnhancedResult;
import com.ai.cloud.workflow.dao.entity.WfNotifyChannel;
import com.ai.cloud.workflow.dao.mapper.WfNotifyChannelMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 通知渠道配置控制器
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-20
 */
@Slf4j
@RestController
@RequestMapping("/workflow/notification")
@RequiredArgsConstructor
public class NotificationChannelConfigController {

    private final WfNotifyChannelMapper channelMapper;

    /** 获取渠道密钥配置 */
    @GetMapping("/channel-configs")
    public EnhancedResult<Map<String, Object>> getChannelConfigs() {
        List<WfNotifyChannel> channels = channelMapper.selectList(null);
        Map<String, Object> result = new HashMap<>();

        for (WfNotifyChannel channel : channels) {
            Map<String, Object> config = new HashMap<>();
            config.put("enabled", channel.getEnabled());
            // 解析 config_json 并合并到结果中
            if (channel.getConfigJson() != null) {
                try {
                    Map<String, Object> jsonConfig =
                            JSON.parseObject(channel.getConfigJson(), Map.class);
                    config.putAll(jsonConfig);
                } catch (Exception e) {
                    log.warn("解析渠道配置 JSON 失败: {}", channel.getChannelCode(), e);
                }
            }
            result.put(channel.getChannelCode(), config);
        }

        return EnhancedResult.success(result);
    }

    /** 保存渠道密钥配置 */
    @PutMapping("/channel-configs")
    public EnhancedResult<Void> saveChannelConfigs(
            @RequestBody Map<String, Map<String, Object>> configs) {
        for (Map.Entry<String, Map<String, Object>> entry : configs.entrySet()) {
            String channelCode = entry.getKey();
            Map<String, Object> configData = entry.getValue();

            // 查询现有记录
            WfNotifyChannel channel =
                    channelMapper.selectOne(
                            new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<
                                            WfNotifyChannel>()
                                    .eq("channel_code", channelCode));

            if (channel == null) {
                channel = new WfNotifyChannel();
                channel.setChannelCode(channelCode);
                channel.setChannelName(ChannelEnum.getDescriptionByCode(channelCode));
                channel.setSort(0);
            }

            // 提取 enabled 字段
            if (configData.containsKey("enabled")) {
                channel.setEnabled((Integer) configData.get("enabled"));
            }

            // 将剩余的字段转为 JSON 存入 config_json
            Map<String, Object> jsonConfig = new HashMap<>(configData);
            jsonConfig.remove("enabled");
            channel.setConfigJson(JSON.toJSONString(jsonConfig));

            if (channel.getId() == null) {
                channelMapper.insert(channel);
            } else {
                channelMapper.updateById(channel);
            }
        }
        return EnhancedResult.success(null);
    }
}
