package com.ai.cloud.wechat.oas.api.dto;

import java.util.List;

import lombok.Data;

/**
 * 数据看板统计 DTO
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-11
 */
@Data
public class DashboardStatsDto {

    /** 今日新增粉丝数 */
    private Integer todayNewFans;

    /** 今日取消关注数 */
    private Integer todayUnsubscribe;

    /** 今日净增粉丝数 */
    private Integer todayNetFans;

    /** 累计粉丝总数 */
    private Integer totalFans;

    /** 今日消息接收数 */
    private Integer todayMessages;

    /** 今日图文阅读数 */
    private Integer todayReads;

    /** 今日图文分享数 */
    private Integer todayShares;

    /** 近7天粉丝增长趋势 */
    private List<TrendDataPoint> fanTrend;

    /** 近7天图文阅读趋势 */
    private List<TrendDataPoint> readTrend;

    /** 趋势数据点 */
    @Data
    public static class TrendDataPoint {
        /** 日期 */
        private String date;

        /** 数值 */
        private Integer value;
    }
}
