package com.ai.cloud.common.log.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ai.cloud.common.log.aspect.OperationLogAspect;

/**
 * 日志自动配置
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-10
 */
@Configuration
public class LogAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public OperationLogAspect operationLogAspect() {
        return new OperationLogAspect();
    }
}
