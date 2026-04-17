package com.ai.cloud.workflow.controller;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ai.cloud.common.core.response.EnhancedResult;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 数据大屏控制器 (Workflow 维度)
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-12
 */
@RestController
@RequestMapping("/workflow/dashboard")
@RequiredArgsConstructor
@Slf4j
public class DashboardController {
    private final Optional<JdbcTemplate> jdbcTemplate;

    /**
     * 获取流程统计数据
     *
     * @return EnhancedResult<Map<String, Object>> 包含总实例数、运行中实例数、待办任务数和平均耗时
     * @author libin
     * @date 2026-04-17 00:00
     */
    @GetMapping("/process-stats")
    public EnhancedResult<Map<String, Object>> getProcessStats() {
        Map<String, Object> result = new HashMap<>();

        // 默认值
        result.put("totalInstances", 0);
        result.put("runningInstances", 0);
        result.put("pendingTasks", 0);
        result.put("avgDuration", 0);

        if (jdbcTemplate.isEmpty()) {
            log.warn("JdbcTemplate 未配置，无法获取流程统计数据");
            return EnhancedResult.success(result);
        }

        try {
            // 1. 总流程实例数
            Integer total =
                    jdbcTemplate
                            .get()
                            .queryForObject("SELECT COUNT(*) FROM ACT_HI_PROCINST", Integer.class);
            result.put("totalInstances", total != null ? total : 0);

            // 2. 运行中实例数 (END_TIME_ 为 null)
            Integer running =
                    jdbcTemplate
                            .get()
                            .queryForObject(
                                    "SELECT COUNT(*) FROM ACT_HI_PROCINST WHERE END_TIME_ IS NULL",
                                    Integer.class);
            result.put("runningInstances", running != null ? running : 0);

            // 3. 待办任务数
            Integer pending =
                    jdbcTemplate
                            .get()
                            .queryForObject("SELECT COUNT(*) FROM ACT_RU_TASK", Integer.class);
            result.put("pendingTasks", pending != null ? pending : 0);

            // 4. 平均耗时 (毫秒转小时)
            Double avgMs =
                    jdbcTemplate
                            .get()
                            .queryForObject(
                                    "SELECT AVG(DURATION_) FROM ACT_HI_PROCINST WHERE DURATION_ IS"
                                            + " NOT NULL",
                                    Double.class);
            if (avgMs != null && avgMs > 0) {
                result.put("avgDuration", Math.round(avgMs / 3600000.0 * 100.0) / 100.0);
            } else {
                result.put("avgDuration", 0);
            }

        } catch (Exception e) {
            log.warn("获取流程统计数据失败 (可能 Flowable 表不存在): {}", e.getMessage());
            // 返回默认 0 值，不阻断接口
        }

        return EnhancedResult.success(result);
    }

    /**
     * 获取最近流程动态 (Top 10)
     *
     * @return EnhancedResult<List<Map<String, Object>>> 最近的流程实例列表，包含流程名称、发起人、开始时间和状态
     * @author libin
     * @date 2026-04-17 00:00
     */
    @GetMapping("/recent-activities")
    public EnhancedResult<java.util.List<Map<String, Object>>> getRecentActivities() {
        java.util.List<Map<String, Object>> activities = new java.util.ArrayList<>();

        if (jdbcTemplate.isEmpty()) {
            return EnhancedResult.success(activities);
        }

        try {
            // 查询最近的流程实例
            String sql =
                    "SELECT NAME_, START_USER_ID_, START_TIME_, END_TIME_ "
                            + "FROM ACT_HI_PROCINST "
                            + "ORDER BY START_TIME_ DESC LIMIT 10";

            java.util.List<Map<String, Object>> rows = jdbcTemplate.get().queryForList(sql);
            for (Map<String, Object> row : rows) {
                Map<String, Object> item = new HashMap<>();
                item.put("processName", row.get("NAME_"));
                item.put("initiator", row.get("START_USER_ID_"));
                item.put("startTime", row.get("START_TIME_"));
                item.put("status", row.get("END_TIME_") == null ? "审批中" : "已完成");
                activities.add(item);
            }
        } catch (Exception e) {
            log.warn("获取最近流程动态失败: {}", e.getMessage());
        }

        return EnhancedResult.success(activities);
    }
}
