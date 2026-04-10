package com.ai.cloud.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * API网关启动类 提供统一的API入口、认证授权、路由转发等功能
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class})
@EnableDiscoveryClient
public class GatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);

        System.out.println("=================================");
        System.out.println("AI Cloud Plus Gateway Started!");
        System.out.println("API Gateway listening on port 8080");
        System.out.println("=================================");
    }
}
