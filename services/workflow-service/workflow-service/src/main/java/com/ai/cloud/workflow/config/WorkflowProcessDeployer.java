package com.ai.cloud.workflow.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;

/**
 * 工作流流程部署服务 已禁用自动部署，改为通过 API 动态导入
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Component
@RequiredArgsConstructor
public class WorkflowProcessDeployer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(WorkflowProcessDeployer.class);

    @Override
    public void run(String... args) throws Exception {
        log.info("工作流引擎已启动，自动部署已禁用。请通过 API 导入流程定义。");
    }
}
