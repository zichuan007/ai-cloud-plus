package com.ai.cloud.rbac.service.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;

import com.ai.cloud.rbac.dao.entity.Dept;
import com.ai.cloud.rbac.dao.entity.User;
import com.ai.cloud.rbac.dao.mapper.UserMapper;
import com.ai.cloud.rbac.service.IDashboardService;
import com.ai.cloud.rbac.service.IDeptService;
import com.ai.cloud.rbac.service.IUserService;

import lombok.RequiredArgsConstructor;

/**
 * 数据看板服务实现
 *
 * @author libin
 * @version V1.0
 * @since 2026-05-14
 */
@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements IDashboardService {

    private final IUserService userService;
    private final IDeptService deptService;
    private final UserMapper userMapper;

    @Override
    public Map<String, Object> getOverview() {
        Map<String, Object> overview = new HashMap<>();
        overview.put("totalUsers", userService.count());
        overview.put("totalDepts", deptService.count());

        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        long todayNewUsers =
                userService.count(
                        new QueryWrapper<User>().lambda().ge(User::getCreateTime, todayStart));
        overview.put("todayNewUsers", todayNewUsers);

        return overview;
    }

    @Override
    public List<Map<String, Object>> getUserTrend() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");
        LocalDate endDate = LocalDate.now().plusDays(1);
        LocalDate startDate = LocalDate.now().minusDays(6);

        // 单次 GROUP BY 查询替代 7 次循环 COUNT
        List<Map<String, Object>> dbResult =
                userMapper.selectUserCountByDateRange(startDate, endDate);

        Map<String, Long> dateCountMap = new HashMap<>();
        for (Map<String, Object> row : dbResult) {
            String date = String.valueOf(row.get("date"));
            long count = ((Number) row.get("count")).longValue();
            dateCountMap.put(date, count);
        }

        List<Map<String, Object>> trend = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            Map<String, Object> point = new HashMap<>();
            point.put("date", date.format(formatter));
            point.put("count", dateCountMap.getOrDefault(date.toString(), 0L));
            trend.add(point);
        }

        return trend;
    }

    @Override
    public List<Map<String, Object>> getDeptDist() {
        List<Dept> depts = deptService.list();

        QueryWrapper<User> countWrapper = new QueryWrapper<>();
        countWrapper.select("department_id", "count(*) as user_count").groupBy("department_id");
        List<Map<String, Object>> userCountList = userService.listMaps(countWrapper);

        Map<Long, Long> deptUserCountMap = new HashMap<>();
        for (Map<String, Object> m : userCountList) {
            Object deptId = m.get("department_id");
            Object count = m.get("user_count");
            if (deptId != null) {
                deptUserCountMap.put(((Number) deptId).longValue(), ((Number) count).longValue());
            }
        }

        return depts.stream()
                .map(
                        dept -> {
                            Map<String, Object> item = new HashMap<>();
                            item.put("name", dept.getName());
                            item.put("value", deptUserCountMap.getOrDefault(dept.getId(), 0L));
                            return item;
                        })
                .collect(Collectors.toList());
    }
}
