package com.ai.cloud.workflow.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * WebClient 配置类 提供共享的 WebClient Bean，避免每个通知策略创建独立实例
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-20
 */
@Configuration
public class WebClientConfig {

    @Bean
    public WebClient webClient() {
        return WebClient.builder().build();
    }
}
