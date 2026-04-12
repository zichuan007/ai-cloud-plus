package com.ai.cloud.common.core.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ai.cloud.common.core.interceptor.SlowQueryInterceptor;

/**
 * 慢查询拦截器自动配置
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-12
 */
@Configuration
@ConditionalOnProperty(
        prefix = "mybatis.slow-query",
        name = "enabled",
        havingValue = "true",
        matchIfMissing = true)
public class SlowQueryAutoConfiguration {

    @Bean
    public SlowQueryInterceptor slowQueryInterceptor() {
        return new SlowQueryInterceptor();
    }
}
