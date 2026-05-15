package com.ai.cloud.common.config;

import java.util.concurrent.Executor;

import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.annotation.EnableAsync;

import lombok.extern.slf4j.Slf4j;

/**
 * 异步配置 - AsyncConfigurer 实现
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Slf4j
@Configuration
@EnableAsync
public class AsyncConfig implements AsyncConfigurer {

    private final Executor appTaskExecutor;

    public AsyncConfig(@Qualifier("appTaskExecutor") Executor appTaskExecutor) {
        this.appTaskExecutor = appTaskExecutor;
    }

    @Override
    public Executor getAsyncExecutor() {
        return appTaskExecutor;
    }

    @Override
    public AsyncUncaughtExceptionHandler getAsyncUncaughtExceptionHandler() {
        return (throwable, method, params) -> {
            log.error(
                    "异步任务执行异常: {} - {} - {}",
                    throwable.getMessage(),
                    method.getName(),
                    params,
                    throwable);
        };
    }
}
