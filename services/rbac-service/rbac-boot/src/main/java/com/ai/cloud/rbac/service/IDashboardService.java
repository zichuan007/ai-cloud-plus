package com.ai.cloud.rbac.service;

import java.util.List;
import java.util.Map;

/**
 * 数据看板服务接口
 *
 * @author libin
 * @version V1.0
 * @since 2026-05-14
 */
public interface IDashboardService {

    /**
     * 获取数据概览
     *
     * @return 概览数据
     * @author libin
     * @date 2026-05-14
     */
    Map<String, Object> getOverview();

    /**
     * 获取用户增长趋势（近7天）
     *
     * @return 趋势数据列表
     * @author libin
     * @date 2026-05-14
     */
    List<Map<String, Object>> getUserTrend();

    /**
     * 获取部门人员分布
     *
     * @return 分布数据列表
     * @author libin
     * @date 2026-05-14
     */
    List<Map<String, Object>> getDeptDist();
}
