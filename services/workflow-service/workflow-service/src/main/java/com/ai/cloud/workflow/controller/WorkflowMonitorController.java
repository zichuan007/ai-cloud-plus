package com.ai.cloud.workflow.controller;

import java.util.List;
import java.util.Map;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ai.cloud.common.core.response.EnhancedResult;
import com.ai.cloud.common.log.annotation.OperationLog;
import com.ai.cloud.workflow.service.WorkflowMonitorService;

/**
 * 流程监控统计控制器
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-11
 */
@Slf4j
@RestController
@RequestMapping("/workflow/monitor")
@RequiredArgsConstructor
public class WorkflowMonitorController {

    private final WorkflowMonitorService workflowMonitorService;

    /**
     * 获取监控统计数据
     *
     * @return EnhancedResult<Map<String, Object>> 监控统计数据
     * @author libin
     * @date 2026-04-17 00:00
     */
    @GetMapping("/statistics")
    @OperationLog(
            module = "流程监控",
            type = OperationLog.OperationType.QUERY,
            description = "获取监控统计数据")
    public EnhancedResult<Map<String, Object>> getMonitorStatistics() {
        try {
            Map<String, Object> stats = workflowMonitorService.getMonitorStatistics();
            return EnhancedResult.success(stats);
        } catch (Exception e) {
            log.error("获取监控统计数据失败", e);
            return EnhancedResult.error("获取监控统计数据失败");
        }
    }

    /**
     * 获取流程实例趋势
     *
     * @return EnhancedResult<List<Map<String, Object>>> 流程实例趋势数据
     * @author libin
     * @date 2026-04-17 00:00
     */
    @GetMapping("/instance-trend")
    @OperationLog(
            module = "流程监控",
            type = OperationLog.OperationType.QUERY,
            description = "获取流程实例趋势")
    public EnhancedResult<List<Map<String, Object>>> getInstanceTrend() {
        try {
            List<Map<String, Object>> trend = workflowMonitorService.getInstanceTrend();
            return EnhancedResult.success(trend);
        } catch (Exception e) {
            log.error("获取流程实例趋势失败", e);
            return EnhancedResult.error("获取流程实例趋势失败");
        }
    }

    /**
     * 获取流程类型分布
     *
     * @return EnhancedResult<List<Map<String, Object>>> 流程类型分布数据
     * @author libin
     * @date 2026-04-17 00:00
     */
    @GetMapping("/type-distribution")
    @OperationLog(
            module = "流程监控",
            type = OperationLog.OperationType.QUERY,
            description = "获取流程类型分布")
    public EnhancedResult<List<Map<String, Object>>> getProcessTypeDistribution() {
        try {
            List<Map<String, Object>> distribution =
                    workflowMonitorService.getProcessTypeDistribution();
            return EnhancedResult.success(distribution);
        } catch (Exception e) {
            log.error("获取流程类型分布失败", e);
            return EnhancedResult.error("获取流程类型分布失败");
        }
    }

    /**
     * 获取运行中流程 TOP 5
     *
     * @return EnhancedResult<List<Map<String, Object>>> 运行中流程TOP5数据
     * @author libin
     * @date 2026-04-17 00:00
     */
    @GetMapping("/top-processes")
    @OperationLog(
            module = "流程监控",
            type = OperationLog.OperationType.QUERY,
            description = "获取运行中流程 TOP 5")
    public EnhancedResult<List<Map<String, Object>>> getTopRunningProcesses() {
        try {
            List<Map<String, Object>> topProcesses =
                    workflowMonitorService.getTopRunningProcesses();
            return EnhancedResult.success(topProcesses);
        } catch (Exception e) {
            log.error("获取运行中流程 TOP 5 失败", e);
            return EnhancedResult.error("获取运行中流程 TOP 5 失败");
        }
    }

    /**
     * 获取超时任务列表
     *
     * @return EnhancedResult<List<Map<String, Object>>> 超时任务列表
     * @author libin
     * @date 2026-04-17 00:00
     */
    @GetMapping("/timeout-tasks")
    @OperationLog(
            module = "流程监控",
            type = OperationLog.OperationType.QUERY,
            description = "获取超时任务列表")
    public EnhancedResult<List<Map<String, Object>>> getTimeoutTasks() {
        try {
            List<Map<String, Object>> timeoutTasks = workflowMonitorService.getTimeoutTasks();
            return EnhancedResult.success(timeoutTasks);
        } catch (Exception e) {
            log.error("获取超时任务列表失败", e);
            return EnhancedResult.error("获取超时任务列表失败");
        }
    }

    /**
     * 获取效率分析数据
     *
     * @return EnhancedResult<Map<String, Object>> 效率分析数据
     * @author libin
     * @date 2026-04-17 00:00
     */
    @GetMapping("/efficiency")
    @OperationLog(
            module = "流程监控",
            type = OperationLog.OperationType.QUERY,
            description = "获取效率分析数据")
    public EnhancedResult<Map<String, Object>> getEfficiencyAnalysis() {
        try {
            Map<String, Object> analysis = workflowMonitorService.getEfficiencyAnalysis();
            return EnhancedResult.success(analysis);
        } catch (Exception e) {
            log.error("获取效率分析数据失败", e);
            return EnhancedResult.error("获取效率分析数据失败");
        }
    }

    /**
     * 获取瓶颈节点数据
     *
     * @return EnhancedResult<List<Map<String, Object>>> 瓶颈节点数据
     * @author libin
     * @date 2026-04-17 00:00
     */
    @GetMapping("/bottlenecks")
    @OperationLog(
            module = "流程监控",
            type = OperationLog.OperationType.QUERY,
            description = "获取瓶颈节点数据")
    public EnhancedResult<List<Map<String, Object>>> getBottleneckNodes() {
        try {
            List<Map<String, Object>> bottlenecks = workflowMonitorService.getBottleneckNodes();
            return EnhancedResult.success(bottlenecks);
        } catch (Exception e) {
            log.error("获取瓶颈节点数据失败", e);
            return EnhancedResult.error("获取瓶颈节点数据失败");
        }
    }

    /**
     * 获取部门审批效率排名
     *
     * @return EnhancedResult<List<Map<String, Object>>> 部门审批效率排名数据
     * @author libin
     * @date 2026-04-17 00:00
     */
    @GetMapping("/department-efficiency")
    @OperationLog(
            module = "流程监控",
            type = OperationLog.OperationType.QUERY,
            description = "获取部门审批效率排名")
    public EnhancedResult<List<Map<String, Object>>> getDepartmentEfficiency() {
        try {
            List<Map<String, Object>> efficiency = workflowMonitorService.getDepartmentEfficiency();
            return EnhancedResult.success(efficiency);
        } catch (Exception e) {
            log.error("获取部门审批效率排名失败", e);
            return EnhancedResult.error("获取部门审批效率排名失败");
        }
    }

    /**
     * 获取流程完成率趋势
     *
     * @return EnhancedResult<List<Map<String, Object>>> 流程完成率趋势数据
     * @author libin
     * @date 2026-04-17 00:00
     */
    @GetMapping("/completion-rate")
    @OperationLog(
            module = "流程监控",
            type = OperationLog.OperationType.QUERY,
            description = "获取流程完成率趋势")
    public EnhancedResult<List<Map<String, Object>>> getCompletionRateTrend() {
        try {
            List<Map<String, Object>> trend = workflowMonitorService.getCompletionRateTrend();
            return EnhancedResult.success(trend);
        } catch (Exception e) {
            log.error("获取流程完成率趋势失败", e);
            return EnhancedResult.error("获取流程完成率趋势失败");
        }
    }

    /**
     * 获取流程节点耗时统计 TOP 10
     *
     * @return EnhancedResult<List<Map<String, Object>>> 流程节点耗时统计数据
     * @author libin
     * @date 2026-04-17 00:00
     */
    @GetMapping("/node-duration")
    @OperationLog(
            module = "流程监控",
            type = OperationLog.OperationType.QUERY,
            description = "获取流程节点耗时统计")
    public EnhancedResult<List<Map<String, Object>>> getNodeDurationStatistics() {
        try {
            List<Map<String, Object>> nodeStats =
                    workflowMonitorService.getNodeDurationStatistics();
            return EnhancedResult.success(nodeStats);
        } catch (Exception e) {
            log.error("获取流程节点耗时统计失败", e);
            return EnhancedResult.error("获取流程节点耗时统计失败");
        }
    }
}
