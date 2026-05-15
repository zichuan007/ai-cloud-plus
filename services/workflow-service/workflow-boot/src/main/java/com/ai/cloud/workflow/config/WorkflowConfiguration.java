package com.ai.cloud.workflow.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ai.cloud.workflow.gateway.ProcessEngineGateway;
import com.ai.cloud.workflow.service.ApprovalRecordService;
import com.ai.cloud.workflow.util.CosignatureHandler;
import com.ai.cloud.workflow.util.WorkflowActionRecorder;

import lombok.extern.slf4j.Slf4j;

/**
 * 工作流配置类 配置工作流引擎的相关组件
 *
 * @author libin
 * @version V2.1.0
 * @since 2026-05-03
 */
@Configuration
@Slf4j
public class WorkflowConfiguration {

    /** 会签任务处理器 */
    @Bean
    public CosignatureHandler cosignatureHandler(ProcessEngineGateway gateway) {
        return new CosignatureHandler(gateway);
    }

    /** 工作流操作日志记录器 */
    @Bean
    public WorkflowActionRecorder workflowActionRecorder(
            ApprovalRecordService approvalRecordService, ProcessEngineGateway gateway) {
        return new WorkflowActionRecorder(approvalRecordService, gateway);
    }
}
