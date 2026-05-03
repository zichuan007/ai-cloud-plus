package com.ai.cloud.workflow.service.impl;

import org.springframework.stereotype.Service;

import com.ai.cloud.workflow.api.dto.ProcessInstanceCompletionContext;
import com.ai.cloud.workflow.api.dto.ProcessInstanceUpdateContext;
import com.ai.cloud.workflow.service.ProcessInstanceViewService;

import lombok.extern.slf4j.Slf4j;

/**
 * 流程实例视图服务实现类 (V2.0 骨架版)
 *
 * @author libin
 * @version V2.0.0
 * @since 2026-05-03
 */
@Slf4j
@Service
public class ProcessInstanceViewServiceImpl implements ProcessInstanceViewService {

    @Override
    public void updateProcessInstanceView(
            String processInstanceId, ProcessInstanceUpdateContext context) {
        // 待实现
    }

    @Override
    public void completeProcessInstanceView(
            String processInstanceId, ProcessInstanceCompletionContext context) {
        // 待实现
    }

    @Override
    public java.util.Map<String, Object> getProcessInstanceVariables(String processInstanceId) {
        return java.util.Collections.emptyMap();
    }
}
