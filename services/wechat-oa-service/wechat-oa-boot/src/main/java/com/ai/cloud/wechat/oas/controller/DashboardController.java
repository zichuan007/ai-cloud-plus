package com.ai.cloud.wechat.oas.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ai.cloud.common.core.response.EnhancedResult;
import com.ai.cloud.wechat.oas.api.dto.DashboardStatsDto;
import com.ai.cloud.wechat.oas.service.IDashboardService;

import lombok.RequiredArgsConstructor;

/**
 * 数据看板控制器
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-17 00:00
 */
@RestController
@RequestMapping("/wechat-oa/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final IDashboardService dashboardService;

    /**
     * 获取数据概览
     *
     * @param accountId 公众号ID
     * @param days 统计天数（默认7天）
     * @return EnhancedResult<DashboardStatsDto> 数据看板统计信息
     * @author libin
     * @date 2026-04-17 00:00
     */
    @GetMapping("/stats")
    public EnhancedResult<DashboardStatsDto> getStats(
            @RequestParam Long accountId, @RequestParam(defaultValue = "7") Integer days) {

        DashboardStatsDto stats = dashboardService.getDashboardStats(accountId, days);
        return EnhancedResult.success(stats);
    }
}
