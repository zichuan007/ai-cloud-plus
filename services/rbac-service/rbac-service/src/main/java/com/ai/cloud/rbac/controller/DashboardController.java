package com.ai.cloud.rbac.controller;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;

import com.ai.cloud.common.core.response.EnhancedResult;
import com.ai.cloud.common.log.annotation.OperationLog;
import com.ai.cloud.rbac.dao.entity.Dept;
import com.ai.cloud.rbac.dao.entity.User;
import com.ai.cloud.rbac.service.IDeptService;
import com.ai.cloud.rbac.service.IUserService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * RBAC 数据看板控制器
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-15
 */
@Slf4j
@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final IUserService userService;
    private final IDeptService deptService;

    /** 获取数据概览 */
    @GetMapping("/overview")
    @OperationLog(module = "数据看板", type = OperationLog.OperationType.QUERY, description = "获取数据概览")
    public EnhancedResult<Map<String, Object>> getOverview() {
        Map<String, Object> overview = new HashMap<>();
        overview.put("totalUsers", userService.count());
        overview.put("totalDepts", deptService.count());

        // 今日新增用户
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        long todayNewUsers =
                userService.count(
                        new QueryWrapper<User>().lambda().ge(User::getCreateTime, todayStart));
        overview.put("todayNewUsers", todayNewUsers);

        return EnhancedResult.success(overview);
    }

    /** 获取用户增长趋势 */
    @GetMapping("/user-trend")
    @OperationLog(
            module = "数据看板",
            type = OperationLog.OperationType.QUERY,
            description = "获取用户增长趋势")
    public EnhancedResult<List<Map<String, Object>>> getUserTrend() {
        List<Map<String, Object>> trend = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");

        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            LocalDateTime dayStart = date.atStartOfDay();
            LocalDateTime dayEnd = date.plusDays(1).atStartOfDay();

            long count =
                    userService.count(
                            new QueryWrapper<User>()
                                    .lambda()
                                    .ge(User::getCreateTime, dayStart)
                                    .lt(User::getCreateTime, dayEnd));

            Map<String, Object> point = new HashMap<>();
            point.put("date", date.format(formatter));
            point.put("count", count);
            trend.add(point);
        }

        return EnhancedResult.success(trend);
    }

    /** 获取部门分布 */
    @GetMapping("/dept-dist")
    @OperationLog(module = "数据看板", type = OperationLog.OperationType.QUERY, description = "获取部门分布")
    public EnhancedResult<List<Map<String, Object>>> getDeptDist() {
        List<Dept> depts = deptService.list();

        List<Map<String, Object>> dist =
                depts.stream()
                        .map(
                                dept -> {
                                    Map<String, Object> item = new HashMap<>();
                                    item.put("name", dept.getName());
                                    item.put(
                                            "value",
                                            userService.count(
                                                    new QueryWrapper<User>()
                                                            .lambda()
                                                            .eq(
                                                                    User::getDepartmentId,
                                                                    dept.getId())));
                                    return item;
                                })
                        .collect(Collectors.toList());

        return EnhancedResult.success(dist);
    }
}
