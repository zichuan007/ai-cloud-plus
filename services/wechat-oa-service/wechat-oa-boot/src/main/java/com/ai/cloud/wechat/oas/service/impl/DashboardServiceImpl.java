package com.ai.cloud.wechat.oas.service.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;

import com.ai.cloud.wechat.oas.api.dto.DashboardStatsDto;
import com.ai.cloud.wechat.oas.dao.entity.FanUser;
import com.ai.cloud.wechat.oas.dao.mapper.FanUserMapper;
import com.ai.cloud.wechat.oas.service.IDashboardService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 数据看板 Service 实现类
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-11
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements IDashboardService {

    private final FanUserMapper fanUserMapper;

    @Override
    public DashboardStatsDto getDashboardStats(Long accountId, Integer days) {
        DashboardStatsDto stats = new DashboardStatsDto();

        // 从数据库获取真实数据
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime yesterdayStart = LocalDate.now().minusDays(1).atStartOfDay();

        // 今日新增粉丝
        long todayNewFans =
                fanUserMapper.selectCount(
                        new QueryWrapper<FanUser>()
                                .lambda()
                                .eq(FanUser::getAccountId, accountId)
                                .ge(FanUser::getCreateTime, todayStart));

        // 昨日新增粉丝（用于计算净增）
        long yesterdayNewFans =
                fanUserMapper.selectCount(
                        new QueryWrapper<FanUser>()
                                .lambda()
                                .eq(FanUser::getAccountId, accountId)
                                .ge(FanUser::getCreateTime, yesterdayStart)
                                .lt(FanUser::getCreateTime, todayStart));

        // 总粉丝数
        long totalFans =
                fanUserMapper.selectCount(
                        new QueryWrapper<FanUser>().lambda().eq(FanUser::getAccountId, accountId));

        // 今日取消关注粉丝 (查询今日 unsubscribeTime 不为空的记录数)
        long todayUnsubscribe =
                fanUserMapper.selectCount(
                        new QueryWrapper<FanUser>()
                                .lambda()
                                .eq(FanUser::getAccountId, accountId)
                                .ge(FanUser::getUnsubscribeTime, todayStart));

        stats.setTodayNewFans((int) todayNewFans);
        stats.setTodayUnsubscribe((int) todayUnsubscribe);
        stats.setTodayNetFans((int) (todayNewFans - todayUnsubscribe));
        stats.setTotalFans((int) totalFans);
        stats.setTodayMessages(0); // 可从消息表统计
        stats.setTodayReads(0); // 可从阅读记录表统计
        stats.setTodayShares(0); // 可从分享记录表统计

        // 生成近N天趋势数据（批量查询 + Java 分组，避免循环查库）
        LocalDateTime trendStart = LocalDate.now().minusDays(days - 1).atStartOfDay();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");

        LambdaQueryWrapper<FanUser> trendWrapper = new LambdaQueryWrapper<>();
        trendWrapper
                .eq(FanUser::getAccountId, accountId)
                .ge(FanUser::getCreateTime, trendStart)
                .select(FanUser::getCreateTime);
        List<FanUser> recentFans = fanUserMapper.selectList(trendWrapper);

        Map<LocalDate, Long> countByDate =
                recentFans.stream()
                        .collect(
                                Collectors.groupingBy(
                                        f -> f.getCreateTime().toLocalDate(),
                                        Collectors.counting()));

        List<DashboardStatsDto.TrendDataPoint> fanTrend = new ArrayList<>();
        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            DashboardStatsDto.TrendDataPoint point = new DashboardStatsDto.TrendDataPoint();
            point.setDate(date.format(formatter));
            point.setValue(countByDate.getOrDefault(date, 0L).intValue());
            fanTrend.add(point);
        }

        stats.setFanTrend(fanTrend);
        stats.setReadTrend(new ArrayList<>()); // 可从阅读记录表统计

        return stats;
    }
}
