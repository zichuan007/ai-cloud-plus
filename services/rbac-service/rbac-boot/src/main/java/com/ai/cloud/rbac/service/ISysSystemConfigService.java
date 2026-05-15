package com.ai.cloud.rbac.service;

import java.util.Map;

import com.baomidou.mybatisplus.extension.service.IService;

import com.ai.cloud.rbac.dao.entity.SysSystemConfig;

/**
 * 系统配置服务接口
 *
 * @author libin
 * @version V1.0
 * @since 2026-05-14
 */
public interface ISysSystemConfigService extends IService<SysSystemConfig> {

    /**
     * 按分组获取所有配置，敏感字段脱敏
     *
     * @return 分组配置 Map (group → (key → value))
     */
    Map<String, Map<String, Object>> getAllGroupedConfigs();

    /**
     * 批量保存配置
     *
     * @param configs 配置键值对
     */
    void saveConfigs(Map<String, Object> configs);

    /**
     * 获取单个配置值
     *
     * @param key 配置键
     * @return 配置值，不存在返回 null
     */
    String getConfigValue(String key);
}
