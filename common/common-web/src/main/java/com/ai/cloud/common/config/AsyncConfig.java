package com.ai.cloud.common.config;

import java.util.Map;
import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

import org.slf4j.MDC;
import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskDecorator;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import com.alibaba.ttl.threadpool.TtlExecutors;

import lombok.extern.slf4j.Slf4j;

/**
 * 异步配置 整合了 TTL (用户上下文透传) 和 MDC (链路追踪透传)
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Slf4j
@Configuration
@EnableAsync
public class AsyncConfig implements AsyncConfigurer {

    @Value("${app.async.core-pool-size:4}")
    private int corePoolSize;

    @Value("${app.async.max-pool-size:8}")
    private int maxPoolSize;

    @Value("${app.async.queue-capacity:100}")
    private int queueCapacity;

    /** MDC 透传装饰器 解决 Spring 异步线程池中 MDC (TraceId) 丢失的问题 */
    private TaskDecorator mdcTaskDecorator() {
        return runnable -> {
            Map<String, String> parentContextMap = MDC.getCopyOfContextMap();
            return () -> {
                Map<String, String> previousContextMap = MDC.getCopyOfContextMap();
                try {
                    if (parentContextMap != null) {
                        MDC.setContextMap(parentContextMap);
                    } else {
                        MDC.clear();
                    }
                    runnable.run();
                } finally {
                    if (previousContextMap != null) {
                        MDC.setContextMap(previousContextMap);
                    } else {
                        MDC.clear();
                    }
                }
            };
        };
    }

    @Bean(name = "appTaskExecutor")
    public Executor appTaskExecutor() {

        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();

        executor.setCorePoolSize(corePoolSize);
        executor.setMaxPoolSize(maxPoolSize);
        executor.setQueueCapacity(queueCapacity);
        executor.setThreadNamePrefix("async-");

        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(60);

        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());

        // 设置 MDC 透传装饰器
        executor.setTaskDecorator(mdcTaskDecorator());

        executor.initialize();
        log.info(
                "默认异步线程池初始化完成, core={}, max={}, queue={}",
                corePoolSize,
                maxPoolSize,
                queueCapacity);

        // 使用 TTL 包装，确保 TransmittableThreadLocal (UserContext) 也能透传
        return TtlExecutors.getTtlExecutor(executor.getThreadPoolExecutor());
    }

    @Bean(name = "mailExecutor")
    public Executor mailExecutor() {

        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(5);
        executor.setQueueCapacity(50);
        executor.setThreadNamePrefix("async-mail-");
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(30);
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());

        // 设置 MDC 透传装饰器
        executor.setTaskDecorator(mdcTaskDecorator());

        executor.initialize();
        log.info("邮件异步线程池初始化完成");
        return TtlExecutors.getTtlExecutor(executor.getThreadPoolExecutor());
    }

    @Bean(name = "heavyExecutor")
    public Executor heavyExecutor() {

        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(4);
        executor.setMaxPoolSize(8);
        executor.setQueueCapacity(200);
        executor.setThreadNamePrefix("async-heavy-");
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(120);
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());

        // 设置 MDC 透传装饰器
        executor.setTaskDecorator(mdcTaskDecorator());

        executor.initialize();
        log.info("重载异步线程池初始化完成");
        return TtlExecutors.getTtlExecutor(executor.getThreadPoolExecutor());
    }

    @Bean(name = "logTaskExecutor")
    public Executor logTaskExecutor() {

        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(5);
        executor.setQueueCapacity(1000);
        executor.setThreadNamePrefix("async-log-");
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(30);
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());

        // 设置 MDC 透传装饰器
        executor.setTaskDecorator(mdcTaskDecorator());

        executor.initialize();
        log.info("日志异步线程池初始化完成");
        return TtlExecutors.getTtlExecutor(executor.getThreadPoolExecutor());
    }

    @Override
    public Executor getAsyncExecutor() {

        return appTaskExecutor();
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
