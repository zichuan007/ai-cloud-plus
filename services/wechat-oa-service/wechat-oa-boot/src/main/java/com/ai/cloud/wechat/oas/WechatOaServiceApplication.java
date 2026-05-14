package com.ai.cloud.wechat.oas;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * 微信公众号平台启动类
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-11
 */
@SpringBootApplication(scanBasePackages = "com.ai.cloud")
@MapperScan("com.ai.cloud.wechat.oas.dao.mapper")
@EnableDiscoveryClient
@EnableFeignClients
public class WechatOaServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(WechatOaServiceApplication.class, args);
    }
}
