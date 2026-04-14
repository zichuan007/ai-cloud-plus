package com.ai.cloud.workflow.config;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;

import org.flowable.bpmn.model.BaseElement;
import org.flowable.bpmn.model.ImplementationType;
import org.flowable.bpmn.model.UserTask;
import org.flowable.engine.delegate.TaskListener;
import org.flowable.engine.impl.bpmn.parser.BpmnParse;
import org.flowable.engine.parse.BpmnParseHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ai.cloud.workflow.service.impl.CustomTaskAssignmentHandler;

import lombok.RequiredArgsConstructor;

/**
 * Flowable 引擎配置 (V2.0 重构版) 通过 BpmnParseHandler 全局注入任务分配监听器到所有 UserTask
 *
 * @author libin
 * @version V2.0.0
 * @since 2026-04-14
 */
@Configuration
@RequiredArgsConstructor
public class FlowableConfig {

    private final CustomTaskAssignmentHandler customTaskAssignmentHandler;

    /** 全局 UserTask 解析处理器 自动为所有用户任务注入创建监听器，实现动态审批人分配 */
    @Bean
    public BpmnParseHandler userTaskParseHandler() {
        return new BpmnParseHandler() {
            @Override
            public Collection<Class<? extends BaseElement>> getHandledTypes() {
                return Collections.singletonList(UserTask.class);
            }

            @Override
            public void parse(BpmnParse bpmnParse, BaseElement element) {
                UserTask userTask = (UserTask) element;

                // 注入自定义任务分配监听器
                org.flowable.bpmn.model.FlowableListener listener =
                        new org.flowable.bpmn.model.FlowableListener();
                listener.setEvent(TaskListener.EVENTNAME_CREATE);
                listener.setImplementationType(
                        ImplementationType.IMPLEMENTATION_TYPE_DELEGATEEXPRESSION);
                listener.setImplementation("${customTaskAssignmentHandler}");

                if (userTask.getTaskListeners() == null) {
                    userTask.setTaskListeners(new ArrayList<>());
                }
                userTask.getTaskListeners().add(listener);
            }
        };
    }
}
