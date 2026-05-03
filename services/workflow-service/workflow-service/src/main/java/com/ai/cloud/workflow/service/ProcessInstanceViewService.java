package com.ai.cloud.workflow.service;

import java.util.Map;

import com.ai.cloud.workflow.api.dto.ProcessInstanceCompletionContext;
import com.ai.cloud.workflow.api.dto.ProcessInstanceUpdateContext;

/**
 * 流程实例视图服务接口 (V2.0 精简版)
 *
 * @author libin
 * @version V2.0.0
 * @since 2026-05-03
 */
public interface ProcessInstanceViewService {

    void updateProcessInstanceView(String processInstanceId, ProcessInstanceUpdateContext context);

    void completeProcessInstanceView(
            String processInstanceId, ProcessInstanceCompletionContext context);

    Map<String, Object> getProcessInstanceVariables(String processInstanceId);
}
