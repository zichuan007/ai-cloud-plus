package com.ai.cloud.workflow.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import com.ai.cloud.workflow.api.vo.FlowNodeRecordVO;
import com.ai.cloud.workflow.dao.entity.WfProcessInstance;

/**
 * 工作流查询服务接口 (V2.0 精简版)
 *
 * @author libin
 * @version V2.0.0
 * @since 2026-05-03
 */
public interface WorkflowQueryService {

    List<WfProcessInstance> queryProcessInstances(
            String processDefinitionKey,
            String status,
            Long initiatorId,
            LocalDateTime startTime,
            LocalDateTime endTime,
            String currentAssignee,
            Long tenantId);

    List<FlowNodeRecordVO> getProcessTimeline(String processInstanceId);

    Map<String, Object> getProcessInstanceVariables(String processInstanceId);
}
