package com.ai.cloud.workflow;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

import com.ai.cloud.rbac.api.client.IUserClient;
import com.ai.cloud.workflow.api.client.IRbacUserClient;
import com.ai.cloud.workflow.api.client.IWorkflowClient;

import lombok.extern.slf4j.Slf4j;

/**
 * 工作流服务启动类
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@SpringBootApplication(scanBasePackages = "com.ai.cloud")
@MapperScan("com.ai.cloud.workflow.dao.mapper")
@EnableDiscoveryClient
@EnableFeignClients(clients = {IWorkflowClient.class, IUserClient.class, IRbacUserClient.class})
@Slf4j
public class WorkflowServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(WorkflowServiceApplication.class, args);
        log.info("工作流服务启动成功");
    }
}
