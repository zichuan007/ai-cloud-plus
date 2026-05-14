package com.ai.cloud.rbac;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * RBAC服务启动类 提供用户、角色、权限等认证授权服务
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@SpringBootApplication(scanBasePackages = {"com.ai.cloud.rbac", "com.ai.cloud.common"})
@MapperScan("com.ai.cloud.rbac.dao.mapper")
@EnableDiscoveryClient
@EnableAsync
@EnableFeignClients
public class RbacServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(RbacServiceApplication.class, args);
    }
}
