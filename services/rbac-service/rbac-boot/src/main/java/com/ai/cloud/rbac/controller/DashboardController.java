package com.ai.cloud.rbac.controller;

import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ai.cloud.common.core.response.EnhancedResult;
import com.ai.cloud.rbac.service.IDashboardService;

import lombok.RequiredArgsConstructor;

/**
 * RBAC 数据看板控制器
 *
 * @author libin
 * @version V2.0
 * @since 2026-04-15
 */
@RestController
@RequestMapping("/rbac/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final IDashboardService dashboardService;

    /**
     * 获取数据概览
     *
     * @return EnhancedResult<Map<String, Object>> 概览数据
     * @author libin
     * @date 2026-05-14
     */
    @GetMapping("/overview")
    public EnhancedResult<Map<String, Object>> getOverview() {
        return EnhancedResult.success(dashboardService.getOverview());
    }

    /**
     * 获取用户增长趋势
     *
     * @return EnhancedResult<List<Map<String, Object>>> 趋势数据
     * @author libin
     * @date 2026-05-14
     */
    @GetMapping("/user-trend")
    public EnhancedResult<List<Map<String, Object>>> getUserTrend() {
        return EnhancedResult.success(dashboardService.getUserTrend());
    }

    /**
     * 获取部门分布
     *
     * @return EnhancedResult<List<Map<String, Object>>> 分布数据
     * @author libin
     * @date 2026-05-14
     */
    @GetMapping("/dept-dist")
    public EnhancedResult<List<Map<String, Object>>> getDeptDist() {
        return EnhancedResult.success(dashboardService.getDeptDist());
    }
}
