package com.ai.cloud.workflow.service;

import java.util.List;
import java.util.Map;

/**
 * 流程监控统计服务接口 基于 Flowable 原表查询监控和统计数据
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-11
 */
public interface WorkflowMonitorService {

    /**
     * 获取监控统计数据
     *
     * @return 监控统计
     */
    Map<String, Object> getMonitorStatistics();

    /**
     * 获取流程实例趋势数据 (近 7 天)
     *
     * @return 趋势数据
     */
    List<Map<String, Object>> getInstanceTrend();

    /**
     * 获取流程类型分布
     *
     * @return 分布数据
     */
    List<Map<String, Object>> getProcessTypeDistribution();

    /**
     * 获取运行中流程 TOP 5
     *
     * @return TOP 5 流程
     */
    List<Map<String, Object>> getTopRunningProcesses();

    /**
     * 获取超时任务列表
     *
     * @return 超时任务列表
     */
    List<Map<String, Object>> getTimeoutTasks();

    /**
     * 获取流程效率分析数据
     *
     * @return 效率分析
     */
    Map<String, Object> getEfficiencyAnalysis();

    /**
     * 获取瓶颈节点数据
     *
     * @return 瓶颈节点
     */
    List<Map<String, Object>> getBottleneckNodes();

    /**
     * 获取部门审批效率排名
     *
     * @return 部门排名
     */
    List<Map<String, Object>> getDepartmentEfficiency();

    /**
     * 获取流程完成率趋势
     *
     * @return 完成率趋势
     */
    List<Map<String, Object>> getCompletionRateTrend();

    /**
     * 获取流程节点耗时统计 TOP 10
     *
     * @return 节点耗时统计
     */
    List<Map<String, Object>> getNodeDurationStatistics();

    /**
     * 获取 SLA 违规统计
     *
     * @return SLA 违规数据
     */
    Map<String, Object> getSlaViolations();
}
