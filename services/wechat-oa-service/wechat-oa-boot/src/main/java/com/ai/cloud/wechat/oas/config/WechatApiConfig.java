package com.ai.cloud.wechat.oas.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

/**
 * 微信 API 调用配置
 *
 * @author libin
 * @version V1.0
 * @since 2026-05-15
 */
@Configuration
public class WechatApiConfig {

    @Bean
    public RestTemplate wechatRestTemplate() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5000);
        factory.setReadTimeout(10000);
        return new RestTemplate(factory);
    }
}
