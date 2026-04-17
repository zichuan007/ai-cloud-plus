package com.ai.cloud.workflow.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.flowable.engine.HistoryService;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.engine.history.HistoricActivityInstance;
import org.flowable.engine.runtime.Execution;
import org.flowable.task.api.Task;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ai.cloud.common.core.response.EnhancedResult;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/** 流程数据监控控制器 用于前端实时观察流程引擎数据变动 */
@Slf4j
@RestController
@RequestMapping("/workflow/monitor")
@RequiredArgsConstructor
public class WorkflowDataMonitorController {
    private final RuntimeService runtimeService;
    private final TaskService taskService;
    private final HistoryService historyService;

    /**
     * 获取流程实例实时快照
     *
     * @param instanceId 流程实例ID
     * @return EnhancedResult<Map<String, Object>> 包含运行任务、流程变量、执行流和历史活动的快照数据
     * @author libin
     * @date 2026-04-17 00:00
     */
    @GetMapping("/instance/{instanceId}/snapshot")
    public EnhancedResult<Map<String, Object>> getInstanceSnapshot(
            @PathVariable String instanceId) {
        Map<String, Object> result = new HashMap<>();

        try {
            // 1. 获取当前运行的任务 (ACT_RU_TASK)
            List<Task> tasks =
                    taskService
                            .createTaskQuery()
                            .processInstanceId(instanceId)
                            .orderByTaskCreateTime()
                            .asc()
                            .list();

            List<Map<String, Object>> taskList = new ArrayList<>();
            for (Task t : tasks) {
                Map<String, Object> map = new HashMap<>();
                map.put("id", t.getId());
                map.put("name", t.getName());
                map.put("assignee", t.getAssignee());
                map.put("createTime", t.getCreateTime());
                map.put("taskDefinitionKey", t.getTaskDefinitionKey());
                taskList.add(map);
            }
            result.put("runningTasks", taskList);

            // 2. 获取流程变量 (ACT_RU_VARIABLE)
            Map<String, Object> variables = runtimeService.getVariables(instanceId);
            result.put("variables", variables);

            // 3. 获取执行流 (ACT_RU_EXECUTION)
            List<Execution> executions =
                    runtimeService.createExecutionQuery().processInstanceId(instanceId).list();
            result.put("executionCount", executions.size());

            // 4. 获取最近的历史活动 (ACT_HI_ACTINST) - 用于看走过的节点
            List<HistoricActivityInstance> history =
                    historyService
                            .createHistoricActivityInstanceQuery()
                            .processInstanceId(instanceId)
                            .orderByHistoricActivityInstanceEndTime()
                            .asc()
                            .list();

            List<Map<String, Object>> historyList = new ArrayList<>();
            for (HistoricActivityInstance h : history) {
                Map<String, Object> map = new HashMap<>();
                map.put("activityId", h.getActivityId());
                map.put("activityName", h.getActivityName());
                map.put("activityType", h.getActivityType());
                map.put("assignee", h.getAssignee());
                map.put("startTime", h.getStartTime());
                map.put("endTime", h.getEndTime());
                map.put("duration", h.getDurationInMillis());
                historyList.add(map);
            }
            result.put("history", historyList);

            return EnhancedResult.success(result);
        } catch (Exception e) {
            log.error("获取流程快照失败", e);
            return EnhancedResult.error("获取流程快照失败");
        }
    }
}
