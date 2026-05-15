package com.ai.cloud.workflow.service.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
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
import org.flowable.engine.runtime.ProcessInstance;
import org.flowable.task.api.Task;
import org.flowable.task.api.history.HistoricTaskInstance;
import org.springframework.stereotype.Service;

import com.ai.cloud.workflow.service.WorkflowMonitorService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 流程监控统计服务实现类 基于 Flowable 原表查询监控和统计数据
 *
 * @author libin
 * @version V2.0
 * @since 2026-04-11
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WorkflowMonitorServiceImpl implements WorkflowMonitorService {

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
            LocalDateTime rangeStart =
                    LocalDateTime.now().minusDays(6).withHour(0).withMinute(0).withSecond(0);

            List<HistoricProcessInstance> startedInstances =
                    historyService
                            .createHistoricProcessInstanceQuery()
                            .startedAfter(java.sql.Timestamp.valueOf(rangeStart))
                            .list();

            List<HistoricProcessInstance> completedInstances =
                    historyService
                            .createHistoricProcessInstanceQuery()
                            .finishedAfter(java.sql.Timestamp.valueOf(rangeStart))
                            .finished()
                            .list();

            Map<LocalDate, Long> startedByDate =
                    startedInstances.stream()
                            .collect(
                                    Collectors.groupingBy(
                                            inst ->
                                                    inst.getStartTime()
                                                            .toInstant()
                                                            .atZone(ZoneId.systemDefault())
                                                            .toLocalDate(),
                                            Collectors.counting()));

            Map<LocalDate, Long> completedByDate =
                    completedInstances.stream()
                            .filter(inst -> inst.getEndTime() != null)
                            .collect(
                                    Collectors.groupingBy(
                                            inst ->
                                                    inst.getEndTime()
                                                            .toInstant()
                                                            .atZone(ZoneId.systemDefault())
                                                            .toLocalDate(),
                                            Collectors.counting()));

            for (int i = 6; i >= 0; i--) {
                LocalDate date = LocalDate.now().minusDays(i);
                Map<String, Object> dayData = new HashMap<>();
                dayData.put("date", date.format(formatter));
                dayData.put("started", startedByDate.getOrDefault(date, 0L));
                dayData.put("completed", completedByDate.getOrDefault(date, 0L));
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
            Map<String, String> defIdToName = new HashMap<>();
            for (ProcessDefinition def : definitions) {
                defIdToName.put(def.getId(), def.getName());
            }

            List<ProcessInstance> runningInstances =
                    runtimeService.createProcessInstanceQuery().active().list();

            Map<String, Long> countByDefId =
                    runningInstances.stream()
                            .collect(
                                    Collectors.groupingBy(
                                            ProcessInstance::getProcessDefinitionId,
                                            Collectors.counting()));

            for (Map.Entry<String, Long> entry : countByDefId.entrySet()) {
                Map<String, Object> item = new HashMap<>();
                item.put("name", defIdToName.getOrDefault(entry.getKey(), entry.getKey()));
                item.put("value", entry.getValue());
                distribution.add(item);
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
            Map<String, String> defIdToName = new HashMap<>();
            for (ProcessDefinition def : definitions) {
                defIdToName.put(def.getId(), def.getName());
            }

            List<ProcessInstance> runningInstances =
                    runtimeService.createProcessInstanceQuery().active().list();

            Map<String, Long> countByDefId =
                    runningInstances.stream()
                            .collect(
                                    Collectors.groupingBy(
                                            ProcessInstance::getProcessDefinitionId,
                                            Collectors.counting()));

            List<HistoricProcessInstance> recentCompleted =
                    historyService
                            .createHistoricProcessInstanceQuery()
                            .finished()
                            .orderByProcessInstanceDuration()
                            .desc()
                            .listPage(0, 100);

            Map<String, List<HistoricProcessInstance>> completedByDefId =
                    recentCompleted.stream()
                            .collect(
                                    Collectors.groupingBy(
                                            HistoricProcessInstance::getProcessDefinitionId));

            List<Map<String, Object>> processStats = new ArrayList<>();
            for (Map.Entry<String, Long> entry : countByDefId.entrySet()) {
                String defId = entry.getKey();
                long count = entry.getValue();

                long avgDuration = 0;
                List<HistoricProcessInstance> completed = completedByDefId.get(defId);
                if (completed != null && !completed.isEmpty()) {
                    avgDuration =
                            completed.stream()
                                            .mapToLong(HistoricProcessInstance::getDurationInMillis)
                                            .sum()
                                    / completed.size();
                }

                Map<String, Object> stat = new HashMap<>();
                stat.put("name", defIdToName.getOrDefault(defId, defId));
                stat.put("count", count);
                stat.put("avgDuration", formatDuration(avgDuration));
                processStats.add(stat);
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
            Map<String, String> defIdToCategory = new HashMap<>();
            for (ProcessDefinition def : definitions) {
                defIdToCategory.put(
                        def.getId(), def.getCategory() != null ? def.getCategory() : def.getName());
            }

            List<HistoricTaskInstance> allFinishedTasks =
                    historyService.createHistoricTaskInstanceQuery().finished().list();

            Map<String, List<HistoricTaskInstance>> tasksByDefId =
                    allFinishedTasks.stream()
                            .collect(
                                    Collectors.groupingBy(
                                            HistoricTaskInstance::getProcessDefinitionId));

            for (Map.Entry<String, List<HistoricTaskInstance>> entry : tasksByDefId.entrySet()) {
                List<HistoricTaskInstance> tasks = entry.getValue();
                if (!tasks.isEmpty()) {
                    long avgDuration =
                            tasks.stream()
                                            .mapToLong(HistoricTaskInstance::getDurationInMillis)
                                            .sum()
                                    / tasks.size();

                    Map<String, Object> dept = new HashMap<>();
                    dept.put("name", defIdToCategory.getOrDefault(entry.getKey(), entry.getKey()));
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
            LocalDateTime rangeStart =
                    LocalDateTime.now()
                            .minusMonths(5)
                            .withDayOfMonth(1)
                            .withHour(0)
                            .withMinute(0)
                            .withSecond(0);

            List<HistoricProcessInstance> startedInstances =
                    historyService
                            .createHistoricProcessInstanceQuery()
                            .startedAfter(java.sql.Timestamp.valueOf(rangeStart))
                            .list();

            List<HistoricProcessInstance> completedInstances =
                    historyService
                            .createHistoricProcessInstanceQuery()
                            .finishedAfter(java.sql.Timestamp.valueOf(rangeStart))
                            .finished()
                            .list();

            Map<String, Long> startedByMonth =
                    startedInstances.stream()
                            .collect(
                                    Collectors.groupingBy(
                                            inst -> {
                                                LocalDate date =
                                                        inst.getStartTime()
                                                                .toInstant()
                                                                .atZone(ZoneId.systemDefault())
                                                                .toLocalDate();
                                                return date.format(formatter);
                                            },
                                            Collectors.counting()));

            Map<String, Long> completedByMonth =
                    completedInstances.stream()
                            .filter(inst -> inst.getEndTime() != null)
                            .collect(
                                    Collectors.groupingBy(
                                            inst -> {
                                                LocalDate date =
                                                        inst.getEndTime()
                                                                .toInstant()
                                                                .atZone(ZoneId.systemDefault())
                                                                .toLocalDate();
                                                return date.format(formatter);
                                            },
                                            Collectors.counting()));

            for (int i = 5; i >= 0; i--) {
                LocalDateTime monthStart = LocalDateTime.now().minusMonths(i).withDayOfMonth(1);
                String monthKey = monthStart.format(formatter);

                long started = startedByMonth.getOrDefault(monthKey, 0L);
                long completed = completedByMonth.getOrDefault(monthKey, 0L);

                Map<String, Object> monthData = new HashMap<>();
                monthData.put("month", monthKey);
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
            java.sql.Timestamp timeoutThreshold =
                    java.sql.Timestamp.valueOf(LocalDateTime.now().minusHours(TIMEOUT_HOURS));

            List<Task> timeoutTasks =
                    taskService.createTaskQuery().taskCreatedBefore(timeoutThreshold).list();
            slaData.put("totalViolations", (long) timeoutTasks.size());

            List<ProcessDefinition> definitions = getLatestProcessDefinitions();
            Map<String, String> defIdToName = new HashMap<>();
            for (ProcessDefinition def : definitions) {
                defIdToName.put(def.getId(), def.getName());
            }

            Map<String, Long> violationsByDefId =
                    timeoutTasks.stream()
                            .collect(
                                    Collectors.groupingBy(
                                            Task::getProcessDefinitionId, Collectors.counting()));

            List<Map<String, Object>> violationsByType = new ArrayList<>();
            for (Map.Entry<String, Long> entry : violationsByDefId.entrySet()) {
                Map<String, Object> item = new HashMap<>();
                item.put("processName", defIdToName.getOrDefault(entry.getKey(), entry.getKey()));
                item.put("violations", entry.getValue());
                violationsByType.add(item);
            }
            slaData.put("violationsByType", violationsByType);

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
