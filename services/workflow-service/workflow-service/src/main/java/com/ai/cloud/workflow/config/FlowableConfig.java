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

/**
 * Flowable 引擎配置 用于注册全局监听器等自定义配置
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-11
 */
@Configuration
public class FlowableConfig {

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

                // 添加全局创建监听器
                org.flowable.bpmn.model.FlowableListener listener =
                        new org.flowable.bpmn.model.FlowableListener();
                listener.setEvent(TaskListener.EVENTNAME_CREATE);
                listener.setImplementationType(
                        ImplementationType.IMPLEMENTATION_TYPE_DELEGATEEXPRESSION);
                listener.setImplementation("${consecutiveNodeSkipListener}");

                if (userTask.getTaskListeners() == null) {
                    userTask.setTaskListeners(new ArrayList<>());
                }
                userTask.getTaskListeners().add(listener);
            }
        };
    }
}
