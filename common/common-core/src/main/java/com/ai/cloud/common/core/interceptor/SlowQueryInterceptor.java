package com.ai.cloud.common.core.interceptor;

import java.util.Properties;

import org.apache.ibatis.cache.CacheKey;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.plugin.Interceptor;
import org.apache.ibatis.plugin.Intercepts;
import org.apache.ibatis.plugin.Invocation;
import org.apache.ibatis.plugin.Plugin;
import org.apache.ibatis.plugin.Signature;
import org.apache.ibatis.session.ResultHandler;
import org.apache.ibatis.session.RowBounds;

import lombok.extern.slf4j.Slf4j;

/**
 * MyBatis 慢查询日志拦截器 自动记录执行时间超过阈值的 SQL 语句
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-12
 */
@Slf4j
@Intercepts({
    @Signature(
            type = Executor.class,
            method = "query",
            args = {MappedStatement.class, Object.class, RowBounds.class, ResultHandler.class}),
    @Signature(
            type = Executor.class,
            method = "query",
            args = {
                MappedStatement.class,
                Object.class,
                RowBounds.class,
                ResultHandler.class,
                CacheKey.class,
                BoundSql.class
            }),
    @Signature(
            type = Executor.class,
            method = "update",
            args = {MappedStatement.class, Object.class})
})
public class SlowQueryInterceptor implements Interceptor {

    /** 慢查询阈值（毫秒），默认 1000ms */
    private long threshold = 1000;

    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        long startTime = System.currentTimeMillis();

        try {
            return invocation.proceed();
        } finally {
            long executionTime = System.currentTimeMillis() - startTime;

            if (executionTime >= threshold) {
                // 获取 SQL 信息
                String sqlInfo = getSqlInfo(invocation);
                log.warn("⚠️ 慢查询检测: 耗时 {}ms, SQL: {}", executionTime, sqlInfo);
            }
        }
    }

    @Override
    public Object plugin(Object target) {
        return Plugin.wrap(target, this);
    }

    @Override
    public void setProperties(Properties properties) {
        String thresholdStr = properties.getProperty("threshold");
        if (thresholdStr != null) {
            this.threshold = Long.parseLong(thresholdStr);
        }
    }

    /** 提取 SQL 信息 */
    private String getSqlInfo(Invocation invocation) {
        try {
            MappedStatement ms = (MappedStatement) invocation.getArgs()[0];
            Object parameterObject = invocation.getArgs()[1];

            BoundSql boundSql = ms.getBoundSql(parameterObject);
            String sql = boundSql.getSql();

            // 简化 SQL（移除多余空白）
            return sql.replaceAll("\\s+", " ").trim();
        } catch (Exception e) {
            return "无法提取 SQL: " + e.getMessage();
        }
    }
}
