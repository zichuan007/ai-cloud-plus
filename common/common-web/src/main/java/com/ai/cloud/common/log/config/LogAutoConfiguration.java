package com.ai.cloud.common.log.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ai.cloud.common.log.aspect.OperationLogAspect;
import com.ai.cloud.common.log.service.SysOperationLogService;

import lombok.RequiredArgsConstructor;

/**
 * 日志自动配置
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-10
 */
@Configuration
@RequiredArgsConstructor
public class LogAutoConfiguration {

    private final SysOperationLogService logService;

    @Bean
    @ConditionalOnMissingBean
    public OperationLogAspect operationLogAspect() {
        return new OperationLogAspect(logService);
    }
}
