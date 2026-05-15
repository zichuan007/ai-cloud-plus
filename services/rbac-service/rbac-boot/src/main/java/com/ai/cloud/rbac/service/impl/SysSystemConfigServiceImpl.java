package com.ai.cloud.rbac.service.impl;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.ai.cloud.rbac.dao.entity.SysSystemConfig;
import com.ai.cloud.rbac.dao.mapper.SysSystemConfigMapper;
import com.ai.cloud.rbac.service.ISysSystemConfigService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 系统配置服务实现类
 *
 * @author libin
 * @version V1.0
 * @since 2026-05-14
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysSystemConfigServiceImpl extends ServiceImpl<SysSystemConfigMapper, SysSystemConfig>
        implements ISysSystemConfigService {

    private final StringRedisTemplate redisTemplate;

    private static final String CACHE_PREFIX = "sys:config:";
    private static final long CACHE_TTL_HOURS = 24;

    private static final Set<String> SENSITIVE_KEYS =
            new HashSet<>(Arrays.asList("fromPassword", "smsSecretKey", "smsAccessKey"));

    @Override
    public Map<String, Map<String, Object>> getAllGroupedConfigs() {
        List<SysSystemConfig> configs =
                list(
                        new LambdaQueryWrapper<SysSystemConfig>()
                                .orderByAsc(SysSystemConfig::getSort));

        Map<String, Map<String, Object>> grouped = new HashMap<>();
        for (SysSystemConfig config : configs) {
            String group = config.getConfigGroup();
            grouped.computeIfAbsent(group, k -> new HashMap<>());

            Object value =
                    SENSITIVE_KEYS.contains(config.getConfigKey())
                            ? "***"
                            : config.getConfigValue();
            grouped.get(group).put(config.getConfigKey(), value);
        }
        return grouped;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveConfigs(Map<String, Object> configs) {
        if (configs == null || configs.isEmpty()) {
            return;
        }

        for (Map.Entry<String, Object> entry : configs.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue() != null ? String.valueOf(entry.getValue()) : null;

            // 脱敏值不更新
            if ("***".equals(value)) {
                continue;
            }

            SysSystemConfig existing =
                    getOne(
                            new LambdaQueryWrapper<SysSystemConfig>()
                                    .eq(SysSystemConfig::getConfigKey, key));

            if (existing != null) {
                existing.setConfigValue(value);
                updateById(existing);
            } else {
                SysSystemConfig newConfig = new SysSystemConfig();
                newConfig.setConfigKey(key);
                newConfig.setConfigValue(value);
                newConfig.setConfigGroup("default");
                save(newConfig);
            }

            // 更新缓存
            if (value != null) {
                redisTemplate
                        .opsForValue()
                        .set(CACHE_PREFIX + key, value, CACHE_TTL_HOURS, TimeUnit.HOURS);
            } else {
                redisTemplate.delete(CACHE_PREFIX + key);
            }
        }

        log.info("系统配置批量保存完成, 配置项数: {}", configs.size());
    }

    @Override
    public String getConfigValue(String key) {
        // 先查缓存
        String cached = redisTemplate.opsForValue().get(CACHE_PREFIX + key);
        if (cached != null) {
            return cached;
        }

        // 缓存未命中，查 DB
        SysSystemConfig config =
                getOne(
                        new LambdaQueryWrapper<SysSystemConfig>()
                                .eq(SysSystemConfig::getConfigKey, key));

        if (config != null && config.getConfigValue() != null) {
            redisTemplate
                    .opsForValue()
                    .set(
                            CACHE_PREFIX + key,
                            config.getConfigValue(),
                            CACHE_TTL_HOURS,
                            TimeUnit.HOURS);
            return config.getConfigValue();
        }

        return null;
    }
}
