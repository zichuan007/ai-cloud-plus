package com.ai.cloud.common.config;

import java.util.Map;
import java.util.concurrent.Executor;

import org.slf4j.MDC;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskDecorator;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

/**
 * 异步线程池 TraceId 透传配置 解决 MDC 基于 ThreadLocal 导致在异步线程中丢失 TraceId 的问题
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-12
 */
@Configuration
public class AsyncTraceConfig {

    /** MDC 上下文透传装饰器 */
    @Bean
    public TaskDecorator mdcTaskDecorator() {
        return runnable -> {
            // 获取主线程的 MDC 上下文
            Map<String, String> contextMap = MDC.getCopyOfContextMap();
            return () -> {
                try {
                    // 在子线程中设置 MDC 上下文
                    if (contextMap != null) {
                        MDC.setContextMap(contextMap);
                    }
                    runnable.run();
                } finally {
                    // 清理子线程 MDC，防止内存泄漏或污染线程池
                    MDC.clear();
                }
            };
        };
    }

    /** 支持 TraceId 透传的异步线程池 业务代码使用 @Async("traceableAsyncExecutor") 即可自动继承 TraceId */
    @Bean("traceableAsyncExecutor")
    public Executor traceableAsyncExecutor(TaskDecorator mdcTaskDecorator) {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(4);
        executor.setMaxPoolSize(8);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("async-trace-");
        // 关键：注入 MDC 透传装饰器
        executor.setTaskDecorator(mdcTaskDecorator);
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(60);
        executor.initialize();
        return executor;
    }
}
