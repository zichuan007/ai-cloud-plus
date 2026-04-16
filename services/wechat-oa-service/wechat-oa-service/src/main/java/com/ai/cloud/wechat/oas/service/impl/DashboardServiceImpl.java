package com.ai.cloud.wechat.oas.service.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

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

        stats.setTodayNewFans((int) todayNewFans);
        stats.setTodayUnsubscribe(
                (int) (yesterdayNewFans - todayNewFans > 0 ? 0 : todayNewFans - yesterdayNewFans));
        stats.setTodayNetFans((int) (todayNewFans - yesterdayNewFans));
        stats.setTotalFans((int) totalFans);
        stats.setTodayMessages(0); // 可从消息表统计
        stats.setTodayReads(0); // 可从阅读记录表统计
        stats.setTodayShares(0); // 可从分享记录表统计

        // 生成近N天趋势数据
        List<DashboardStatsDto.TrendDataPoint> fanTrend = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");

        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            LocalDateTime dayStart = date.atStartOfDay();
            LocalDateTime dayEnd = date.plusDays(1).atStartOfDay();

            long count =
                    fanUserMapper.selectCount(
                            new QueryWrapper<FanUser>()
                                    .lambda()
                                    .eq(FanUser::getAccountId, accountId)
                                    .ge(FanUser::getCreateTime, dayStart)
                                    .lt(FanUser::getCreateTime, dayEnd));

            DashboardStatsDto.TrendDataPoint point = new DashboardStatsDto.TrendDataPoint();
            point.setDate(date.format(formatter));
            point.setValue((int) count);
            fanTrend.add(point);
        }

        stats.setFanTrend(fanTrend);
        stats.setReadTrend(new ArrayList<>()); // 可从阅读记录表统计

        return stats;
    }
}
