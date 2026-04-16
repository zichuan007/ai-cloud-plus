package com.ai.cloud.workflow.service.impl;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.flowable.engine.HistoryService;
import org.flowable.engine.RepositoryService;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.engine.history.HistoricActivityInstance;
import org.flowable.engine.history.HistoricProcessInstance;
import org.flowable.engine.repository.ProcessDefinition;
import org.flowable.task.api.Task;
import org.flowable.task.api.history.HistoricTaskInstance;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.ai.cloud.workflow.service.WorkflowMonitorService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 流程监控统计服务实现类 基于 Flowable 原表查询监控和统计数据
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-11
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WorkflowMonitorServiceImpl implements WorkflowMonitorService {
    private static final Logger log = LoggerFactory.getLogger(WorkflowMonitorServiceImpl.class);

    private static final long TIMEOUT_HOURS = 2;

    private final RuntimeService runtimeService;
    private final TaskService taskService;
    private final HistoryService historyService;
    private final RepositoryService repositoryService;

    @Override
    public Map<String, Object> getMonitorStatistics() {
        Map<String, Object> stats = new HashMap<>();

        try {
            long runningInstances = runtimeService.createProcessInstanceQuery().active().count();
            stats.put("runningInstances", runningInstances);

            long pendingTasks = taskService.createTaskQuery().count();
            stats.put("pendingTasks", pendingTasks);

            LocalDateTime todayStart = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
            long completedToday =
                    historyService
                            .createHistoricProcessInstanceQuery()
                            .finished()
                            .finishedAfter(java.sql.Timestamp.valueOf(todayStart))
                            .count();
            stats.put("completedToday", completedToday);

            long timeoutTasks =
                    taskService
                            .createTaskQuery()
                            .taskCreatedBefore(
                                    java.sql.Timestamp.valueOf(
                                            LocalDateTime.now().minusHours(TIMEOUT_HOURS)))
                            .count();
            stats.put("timeoutTasks", timeoutTasks);

        } catch (Exception e) {
            log.error("获取监控统计数据失败", e);
        }

        return stats;
    }

    @Override
    public List<Map<String, Object>> getInstanceTrend() {
        List<Map<String, Object>> trend = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");

        try {
            for (int i = 6; i >= 0; i--) {
                LocalDateTime dayStart =
                        LocalDateTime.now().minusDays(i).withHour(0).withMinute(0).withSecond(0);
                LocalDateTime dayEnd = dayStart.plusDays(1);

                Map<String, Object> dayData = new HashMap<>();
                dayData.put("date", dayStart.format(formatter));

                long started =
                        historyService
                                .createHistoricProcessInstanceQuery()
                                .startedAfter(java.sql.Timestamp.valueOf(dayStart))
                                .startedBefore(java.sql.Timestamp.valueOf(dayEnd))
                                .count();
                dayData.put("started", started);

                long completed =
                        historyService
                                .createHistoricProcessInstanceQuery()
                                .finishedAfter(java.sql.Timestamp.valueOf(dayStart))
                                .finishedBefore(java.sql.Timestamp.valueOf(dayEnd))
                                .count();
                dayData.put("completed", completed);

                trend.add(dayData);
            }
        } catch (Exception e) {
            log.error("获取流程实例趋势失败", e);
        }

        return trend;
    }

    @Override
    public List<Map<String, Object>> getProcessTypeDistribution() {
        List<Map<String, Object>> distribution = new ArrayList<>();

        try {
            List<ProcessDefinition> definitions = getLatestProcessDefinitions();

            for (ProcessDefinition def : definitions) {
                long count =
                        runtimeService
                                .createProcessInstanceQuery()
                                .processDefinitionId(def.getId())
                                .active()
                                .count();

                if (count > 0) {
                    Map<String, Object> item = new HashMap<>();
                    item.put("name", def.getName());
                    item.put("value", count);
                    distribution.add(item);
                }
            }
        } catch (Exception e) {
            log.error("获取流程类型分布失败", e);
        }

        return distribution;
    }

    @Override
    public List<Map<String, Object>> getTopRunningProcesses() {
        List<Map<String, Object>> topProcesses = new ArrayList<>();

        try {
            List<ProcessDefinition> definitions = getLatestProcessDefinitions();

            List<Map<String, Object>> processStats = new ArrayList<>();

            for (ProcessDefinition def : definitions) {
                long count =
                        runtimeService
                                .createProcessInstanceQuery()
                                .processDefinitionId(def.getId())
                                .active()
                                .count();

                if (count > 0) {
                    List<HistoricProcessInstance> instances =
                            historyService
                                    .createHistoricProcessInstanceQuery()
                                    .processDefinitionId(def.getId())
                                    .finished()
                                    .orderByProcessInstanceDuration()
                                    .desc()
                                    .listPage(0, 10);

                    long avgDuration = 0;
                    if (!instances.isEmpty()) {
                        avgDuration =
                                instances.stream()
                                                .mapToLong(
                                                        HistoricProcessInstance
                                                                ::getDurationInMillis)
                                                .sum()
                                        / instances.size();
                    }

                    Map<String, Object> stat = new HashMap<>();
                    stat.put("name", def.getName());
                    stat.put("count", count);
                    stat.put("avgDuration", formatDuration(avgDuration));
                    processStats.add(stat);
                }
            }

            topProcesses =
                    processStats.stream()
                            .sorted(
                                    (a, b) ->
                                            Long.compare(
                                                    (long) b.get("count"), (long) a.get("count")))
                            .limit(5)
                            .collect(Collectors.toList());

        } catch (Exception e) {
            log.error("获取运行中流程 TOP 5 失败", e);
        }

        return topProcesses;
    }

    @Override
    public List<Map<String, Object>> getTimeoutTasks() {
        List<Map<String, Object>> timeoutTasks = new ArrayList<>();

        try {
            List<Task> tasks =
                    taskService
                            .createTaskQuery()
                            .taskCreatedBefore(
                                    java.sql.Timestamp.valueOf(
                                            LocalDateTime.now().minusHours(TIMEOUT_HOURS)))
                            .orderByTaskCreateTime()
                            .asc()
                            .list();

            for (Task task : tasks) {
                Map<String, Object> taskInfo = new HashMap<>();
                taskInfo.put("taskId", task.getId());
                taskInfo.put("taskName", task.getName());
                taskInfo.put("assignee", task.getAssignee());
                taskInfo.put("createTime", task.getCreateTime());

                long timeoutMinutes =
                        (System.currentTimeMillis() - task.getCreateTime().getTime()) / 60000;
                taskInfo.put("timeout", formatDurationMinutes(timeoutMinutes));

                timeoutTasks.add(taskInfo);
            }
        } catch (Exception e) {
            log.error("获取超时任务失败", e);
        }

        return timeoutTasks;
    }

    @Override
    public Map<String, Object> getEfficiencyAnalysis() {
        Map<String, Object> analysis = new HashMap<>();

        try {
            long totalInstances = historyService.createHistoricProcessInstanceQuery().count();
            long completedInstances =
                    historyService.createHistoricProcessInstanceQuery().finished().count();

            double completionRate =
                    totalInstances > 0 ? (double) completedInstances / totalInstances * 100 : 0;
            analysis.put("completionRate", String.format("%.1f", completionRate));

            List<HistoricTaskInstance> tasks =
                    historyService
                            .createHistoricTaskInstanceQuery()
                            .finished()
                            .orderByHistoricTaskInstanceDuration()
                            .asc()
                            .listPage(0, 100);

            if (!tasks.isEmpty()) {
                long avgDuration =
                        tasks.stream().mapToLong(HistoricTaskInstance::getDurationInMillis).sum()
                                / tasks.size();
                analysis.put("avgApprovalSpeed", formatDuration(avgDuration));
            }

            long totalPendingTasks = taskService.createTaskQuery().count();
            long timeoutCount =
                    taskService
                            .createTaskQuery()
                            .taskCreatedBefore(
                                    java.sql.Timestamp.valueOf(
                                            LocalDateTime.now().minusHours(TIMEOUT_HOURS)))
                            .count();
            long onTimeTasks = totalPendingTasks - timeoutCount;
            double onTimeRate =
                    totalPendingTasks > 0 ? (double) onTimeTasks / totalPendingTasks * 100 : 100;
            analysis.put("onTimeRate", String.format("%.1f", onTimeRate));

        } catch (Exception e) {
            log.error("获取效率分析数据失败", e);
        }

        return analysis;
    }

    @Override
    public List<Map<String, Object>> getBottleneckNodes() {
        List<Map<String, Object>> bottlenecks = new ArrayList<>();

        try {
            List<HistoricActivityInstance> activities = getTopDurationActivities();

            for (HistoricActivityInstance activity : activities) {
                if (activity.getDurationInMillis() != null && activity.getDurationInMillis() > 0) {
                    Map<String, Object> node = new HashMap<>();
                    node.put("nodeId", activity.getActivityId());
                    node.put("nodeName", activity.getActivityName());
                    node.put("nodeType", activity.getActivityType());
                    node.put("avgDuration", formatDuration(activity.getDurationInMillis()));
                    bottlenecks.add(node);
                }
            }
        } catch (Exception e) {
            log.error("获取瓶颈节点失败", e);
        }

        return bottlenecks;
    }

    @Override
    public List<Map<String, Object>> getDepartmentEfficiency() {
        List<Map<String, Object>> efficiency = new ArrayList<>();

        try {
            List<ProcessDefinition> definitions = getLatestProcessDefinitions();

            for (ProcessDefinition def : definitions) {
                List<HistoricTaskInstance> tasks =
                        historyService
                                .createHistoricTaskInstanceQuery()
                                .processDefinitionId(def.getId())
                                .finished()
                                .list();

                if (!tasks.isEmpty()) {
                    long avgDuration =
                            tasks.stream()
                                            .mapToLong(HistoricTaskInstance::getDurationInMillis)
                                            .sum()
                                    / tasks.size();

                    Map<String, Object> dept = new HashMap<>();
                    dept.put("name", def.getCategory() != null ? def.getCategory() : def.getName());
                    dept.put("avgDuration", formatDuration(avgDuration));
                    dept.put("taskCount", tasks.size());
                    efficiency.add(dept);
                }
            }
        } catch (Exception e) {
            log.error("获取部门效率排名失败", e);
        }

        return efficiency;
    }

    @Override
    public List<Map<String, Object>> getCompletionRateTrend() {
        List<Map<String, Object>> trend = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");

        try {
            for (int i = 5; i >= 0; i--) {
                LocalDateTime monthStart =
                        LocalDateTime.now()
                                .minusMonths(i)
                                .withDayOfMonth(1)
                                .withHour(0)
                                .withMinute(0)
                                .withSecond(0);
                LocalDateTime monthEnd = monthStart.plusMonths(1);

                long started =
                        historyService
                                .createHistoricProcessInstanceQuery()
                                .startedAfter(java.sql.Timestamp.valueOf(monthStart))
                                .startedBefore(java.sql.Timestamp.valueOf(monthEnd))
                                .count();

                long completed =
                        historyService
                                .createHistoricProcessInstanceQuery()
                                .finishedAfter(java.sql.Timestamp.valueOf(monthStart))
                                .finishedBefore(java.sql.Timestamp.valueOf(monthEnd))
                                .count();

                Map<String, Object> monthData = new HashMap<>();
                monthData.put("month", monthStart.format(formatter));
                monthData.put(
                        "rate",
                        started > 0
                                ? String.format("%.1f", (double) completed / started * 100)
                                : "0.0");
                trend.add(monthData);
            }
        } catch (Exception e) {
            log.error("获取完成率趋势失败", e);
        }

        return trend;
    }

    @Override
    public List<Map<String, Object>> getNodeDurationStatistics() {
        List<Map<String, Object>> nodeStats = new ArrayList<>();

        try {
            List<HistoricActivityInstance> activities = getTopDurationActivities();

            int rank = 1;
            for (HistoricActivityInstance activity : activities) {
                if (activity.getDurationInMillis() != null && activity.getDurationInMillis() > 0) {
                    Map<String, Object> stat = new HashMap<>();
                    stat.put("rank", rank++);
                    stat.put("nodeId", activity.getActivityId());
                    stat.put("nodeName", activity.getActivityName());
                    stat.put("processName", activity.getProcessDefinitionId());
                    stat.put("avgDuration", formatDuration(activity.getDurationInMillis()));
                    stat.put("maxDuration", formatDuration(activity.getDurationInMillis()));
                    stat.put("count", 1);
                    nodeStats.add(stat);
                }
            }
        } catch (Exception e) {
            log.error("获取节点耗时统计失败", e);
        }

        return nodeStats;
    }

    @Override
    public Map<String, Object> getSlaViolations() {
        Map<String, Object> slaData = new HashMap<>();

        try {
            // 1. 统计超时任务总数
            long totalTimeoutTasks =
                    taskService
                            .createTaskQuery()
                            .taskCreatedBefore(
                                    java.sql.Timestamp.valueOf(
                                            LocalDateTime.now().minusHours(TIMEOUT_HOURS)))
                            .count();
            slaData.put("totalViolations", totalTimeoutTasks);

            // 2. 统计各流程类型的超时比例
            List<ProcessDefinition> definitions = getLatestProcessDefinitions();
            List<Map<String, Object>> violationsByType = new ArrayList<>();

            for (ProcessDefinition def : definitions) {
                long typeTimeoutCount =
                        taskService
                                .createTaskQuery()
                                .processDefinitionId(def.getId())
                                .taskCreatedBefore(
                                        java.sql.Timestamp.valueOf(
                                                LocalDateTime.now().minusHours(TIMEOUT_HOURS)))
                                .count();

                if (typeTimeoutCount > 0) {
                    Map<String, Object> item = new HashMap<>();
                    item.put("processName", def.getName());
                    item.put("violations", typeTimeoutCount);
                    violationsByType.add(item);
                }
            }
            slaData.put("violationsByType", violationsByType);

            // 3. 严重超时 (超过 24 小时)
            long criticalViolations =
                    taskService
                            .createTaskQuery()
                            .taskCreatedBefore(
                                    java.sql.Timestamp.valueOf(LocalDateTime.now().minusHours(24)))
                            .count();
            slaData.put("criticalViolations", criticalViolations);

        } catch (Exception e) {
            log.error("获取 SLA 违规统计失败", e);
        }

        return slaData;
    }

    private List<ProcessDefinition> getLatestProcessDefinitions() {
        return repositoryService.createProcessDefinitionQuery().latestVersion().list();
    }

    private List<HistoricActivityInstance> getTopDurationActivities() {
        return historyService
                .createHistoricActivityInstanceQuery()
                .finished()
                .orderByHistoricActivityInstanceDuration()
                .desc()
                .listPage(0, 10);
    }

    private String formatDuration(long millis) {
        if (millis <= 0) {
            return "0 分钟";
        }

        long hours = millis / 3600000;
        long minutes = (millis % 3600000) / 60000;

        if (hours > 0) {
            return hours + " 小时 " + minutes + " 分钟";
        }
        return minutes + " 分钟";
    }

    private String formatDurationMinutes(long minutes) {
        if (minutes < 60) {
            return minutes + " 分钟";
        }
        long hours = minutes / 60;
        long mins = minutes % 60;
        return hours + " 小时 " + mins + " 分钟";
    }
}
