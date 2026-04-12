package com.ai.cloud.workflow.config;

import org.flowable.common.engine.api.delegate.event.FlowableEventListener;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.spring.SpringProcessEngineConfiguration;
import org.flowable.spring.boot.EngineConfigurationConfigurer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;

import com.ai.cloud.workflow.service.ApprovalRecordService;
import com.ai.cloud.workflow.service.WorkflowEventListener;
import com.ai.cloud.workflow.util.CosignatureHandler;
import com.ai.cloud.workflow.util.WorkflowActionRecorder;

import lombok.extern.slf4j.Slf4j;

/**
 * 工作流配置类 配置Flowable工作流引擎的相关组件
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Slf4j
@Configuration
public class WorkflowConfiguration {

    private final WorkflowEventListener workflowEventListener;

    public WorkflowConfiguration(@Lazy WorkflowEventListener workflowEventListener) {
        this.workflowEventListener = workflowEventListener;
    }

    /**
     * 配置Flowable引擎事件监听器 注册自定义的工作流事件监听器
     *
     * @return 引擎配置修改器
     */
    @Bean
    public EngineConfigurationConfigurer<SpringProcessEngineConfiguration>
            configurationConfigurer() {

        return configuration -> {
            log.info("配置工作流引擎参数");
            configuration.setEnableEventDispatcher(true); // 启用事件分发
            configuration.setDbHistoryUsed(true); // 启用历史数据存储
            configuration.setAsyncExecutorActivate(false); // 禁用异步执行器（开发环境）

            log.info("工作流引擎配置完成");
        };
    }

    /**
     * 注册自定义事件监听器Bean 显式注册事件监听器
     *
     * @return 事件监听器
     */
    @Bean
    public FlowableEventListener customFlowableEventListener() {

        return workflowEventListener;
    }

    /** 会签任务处理器 */
    @Bean
    public CosignatureHandler cosignatureHandler(
            RuntimeService runtimeService, TaskService taskService) {
        return new CosignatureHandler(runtimeService, taskService);
    }

    /** 工作流操作日志记录器 */
    @Bean
    public WorkflowActionRecorder workflowActionRecorder(
            ApprovalRecordService approvalRecordService,
            TaskService taskService,
            RuntimeService runtimeService) {
        return new WorkflowActionRecorder(approvalRecordService, taskService, runtimeService);
    }
}
