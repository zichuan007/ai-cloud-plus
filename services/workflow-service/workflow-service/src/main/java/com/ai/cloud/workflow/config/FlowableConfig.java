package com.ai.cloud.workflow.config;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.flowable.common.engine.api.delegate.event.FlowableEngineEventType;
import org.flowable.common.engine.api.delegate.event.FlowableEventListener;
import org.flowable.spring.SpringProcessEngineConfiguration;
import org.flowable.spring.boot.EngineConfigurationConfigurer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ai.cloud.workflow.listener.FlowableEventBridge;
import com.ai.cloud.workflow.service.impl.CustomTaskAssignmentHandler;

import lombok.RequiredArgsConstructor;

/**
 * Flowable 引擎配置 (V2.0 重构版) 通过 BpmnParseHandler 全局注入任务分配监听器到所有 UserTask 注册事件桥接器，将 Flowable 事件转换为
 * Spring 事件
 *
 * @author libin
 * @version V2.0.0
 * @since 2026-04-14
 */
@Configuration
@RequiredArgsConstructor
public class FlowableConfig {

    private final CustomTaskAssignmentHandler customTaskAssignmentHandler;
    private final FlowableEventBridge flowableEventBridge;

    /** 全局 UserTask 解析处理器 自动为所有用户任务注入创建监听器，实现动态审批人分配 */
    @Bean
    public org.flowable.engine.parse.BpmnParseHandler userTaskParseHandler() {
        return new org.flowable.engine.parse.BpmnParseHandler() {
            @Override
            public java.util.Collection<Class<? extends org.flowable.bpmn.model.BaseElement>>
                    getHandledTypes() {
                return Collections.singletonList(org.flowable.bpmn.model.UserTask.class);
            }

            @Override
            public void parse(
                    org.flowable.engine.impl.bpmn.parser.BpmnParse bpmnParse,
                    org.flowable.bpmn.model.BaseElement element) {
                org.flowable.bpmn.model.UserTask userTask =
                        (org.flowable.bpmn.model.UserTask) element;

                // 注入自定义任务分配监听器
                org.flowable.bpmn.model.FlowableListener listener =
                        new org.flowable.bpmn.model.FlowableListener();
                listener.setEvent(org.flowable.engine.delegate.TaskListener.EVENTNAME_CREATE);
                listener.setImplementationType(
                        org.flowable.bpmn.model.ImplementationType
                                .IMPLEMENTATION_TYPE_DELEGATEEXPRESSION);
                listener.setImplementation("${customTaskAssignmentHandler}");

                if (userTask.getTaskListeners() == null) {
                    userTask.setTaskListeners(new ArrayList<>());
                }
                userTask.getTaskListeners().add(listener);
            }
        };
    }

    /** 配置 Flowable 引擎事件监听器 注册事件桥接器，统一处理 Flowable 事件转发 */
    @Bean
    public EngineConfigurationConfigurer<SpringProcessEngineConfiguration>
            flowableEventConfigurer() {
        return configuration -> {
            Map<String, List<FlowableEventListener>> listeners = new HashMap<>();

            // 统一注册事件桥接器
            List<String> eventTypes =
                    List.of(
                            FlowableEngineEventType.TASK_CREATED.name(),
                            FlowableEngineEventType.TASK_COMPLETED.name(),
                            FlowableEngineEventType.PROCESS_COMPLETED.name());

            for (String eventType : eventTypes) {
                listeners.put(
                        eventType, new ArrayList<>(Collections.singletonList(flowableEventBridge)));
            }

            configuration.setTypedEventListeners(listeners);
            configuration.setEnableEventDispatcher(true);
            configuration.setDbHistoryUsed(true);
            configuration.setAsyncExecutorActivate(false);
        };
    }
}
