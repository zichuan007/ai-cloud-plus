package com.ai.cloud.wechat.oas.service;

import com.ai.cloud.wechat.oas.api.dto.DashboardStatsDto;

/**
 * 数据看板 Service 接口
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-17 00:00
 */
public interface IDashboardService {

    /**
     * 获取数据看板统计
     *
     * @param accountId 公众号ID
     * @param days 天数
     * @return 统计数据
     * @author libin
     * @date 2026-04-17 00:00
     */
    DashboardStatsDto getDashboardStats(Long accountId, Integer days);
}
