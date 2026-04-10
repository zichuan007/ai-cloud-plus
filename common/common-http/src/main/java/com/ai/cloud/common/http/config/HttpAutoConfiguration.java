package com.ai.cloud.common.http.config;

import java.time.Duration;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

import com.ai.cloud.common.http.client.EnhancedHttpClient;
import com.ai.cloud.common.http.interceptor.TraceLoggingFilter;

/**
 * HTTP 客户端自动配置
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-10
 */
@Configuration
public class HttpAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public WebClient webClient() {
        return WebClient.builder()
                .filter(new TraceLoggingFilter())
                .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(16 * 1024 * 1024))
                .build();
    }

    @Bean
    @ConditionalOnMissingBean
    public EnhancedHttpClient enhancedHttpClient(WebClient webClient) {
        return EnhancedHttpClient.builder()
                .maxRetries(3)
                .retryDelay(Duration.ofMillis(500))
                .connectTimeout(Duration.ofSeconds(5))
                .readTimeout(Duration.ofSeconds(10))
                .build();
    }
}
