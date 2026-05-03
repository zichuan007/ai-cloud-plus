package com.ai.cloud.workflow.service.impl;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import com.ai.cloud.workflow.api.vo.FlowNodeRecordVO;
import com.ai.cloud.workflow.dao.entity.WfApprovalRecord;
import com.ai.cloud.workflow.dao.entity.WfProcessInstance;
import com.ai.cloud.workflow.dao.mapper.WfApprovalRecordMapper;
import com.ai.cloud.workflow.dao.mapper.WfProcessInstanceMapper;
import com.ai.cloud.workflow.gateway.ProcessEngineGateway;
import com.ai.cloud.workflow.gateway.dto.HistoricTaskDetail;
import com.ai.cloud.workflow.service.WorkflowQueryService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 工作流查询服务实现类 (V2.0 完整版)
 *
 * @author libin
 * @version V2.0.0
 * @since 2026-05-03
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WorkflowQueryServiceImpl implements WorkflowQueryService {

    private final WfProcessInstanceMapper processInstanceMapper;
    private final WfApprovalRecordMapper approvalRecordMapper;
    private final ProcessEngineGateway gateway;

    @Override
    public List<WfProcessInstance> queryProcessInstances(
            String processDefKey,
            String status,
            Long initiatorId,
            LocalDateTime startTime,
            LocalDateTime endTime,
            String currentAssignee,
            Long tenantId) {

        LambdaQueryWrapper<WfProcessInstance> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper
                .eq(processDefKey != null, WfProcessInstance::getProcessDefKey, processDefKey)
                .eq(status != null, WfProcessInstance::getStatus, status)
                .eq(initiatorId != null, WfProcessInstance::getInitiatorId, initiatorId.toString())
                .like(
                        currentAssignee != null,
                        WfProcessInstance::getCurrentAssignee,
                        currentAssignee)
                .ge(startTime != null, WfProcessInstance::getStartTime, startTime)
                .le(endTime != null, WfProcessInstance::getStartTime, endTime)
                .eq(tenantId != null, WfProcessInstance::getTenantId, tenantId)
                .eq(WfProcessInstance::getDeleteFlag, 0)
                .orderByDesc(WfProcessInstance::getStartTime);

        return processInstanceMapper.selectList(queryWrapper);
    }

    @Override
    public List<FlowNodeRecordVO> getProcessTimeline(String processInstanceId) {
        // 1. 从业务表查询审批记录
        LambdaQueryWrapper<WfApprovalRecord> recordQuery = new LambdaQueryWrapper<>();
        recordQuery
                .eq(WfApprovalRecord::getProcessInstanceId, processInstanceId)
                .eq(WfApprovalRecord::getDeleteFlag, 0)
                .orderByAsc(WfApprovalRecord::getActionTime);

        List<WfApprovalRecord> records = approvalRecordMapper.selectList(recordQuery);

        // 2. 从 Flowable 历史表查询任务记录
        List<HistoricTaskDetail> historicTasks =
                gateway.getHistoricTasksByProcessInstanceId(processInstanceId);

        // 3. 合并并转换为 VO
        List<FlowNodeRecordVO> timeline = new ArrayList<>();

        // 添加审批记录
        for (WfApprovalRecord record : records) {
            FlowNodeRecordVO vo = new FlowNodeRecordVO();
            vo.setNodeId(record.getNodeDefKey());
            vo.setNodeName(record.getNodeName());
            vo.setAssigneeId(record.getOperatorId());
            vo.setAssigneeName(record.getOperatorName());
            vo.setAction(record.getAction());
            vo.setComment(record.getComment());
            vo.setTime(
                    record.getActionTime() != null
                            ? java.util.Date.from(
                                    record.getActionTime()
                                            .atZone(java.time.ZoneId.systemDefault())
                                            .toInstant())
                            : null);
            vo.setStatus("COMPLETED");
            timeline.add(vo);
        }

        // 添加历史任务记录 (去重)
        for (HistoricTaskDetail task : historicTasks) {
            boolean exists =
                    timeline.stream()
                            .anyMatch(
                                    vo ->
                                            vo.getNodeName() != null
                                                    && vo.getNodeName().equals(task.getTaskName()));
            if (!exists) {
                FlowNodeRecordVO vo = new FlowNodeRecordVO();
                vo.setNodeId(task.getTaskDefinitionKey());
                vo.setNodeName(task.getTaskName());
                vo.setAssigneeId(task.getAssignee());
                vo.setAction("PENDING");
                vo.setTime(
                        task.getEndTime() != null
                                ? java.util.Date.from(
                                        task.getEndTime()
                                                .atZone(java.time.ZoneId.systemDefault())
                                                .toInstant())
                                : null);
                vo.setStatus(task.getEndTime() != null ? "COMPLETED" : "RUNNING");
                timeline.add(vo);
            }
        }

        // 按时间排序
        return timeline.stream()
                .sorted(
                        (a, b) -> {
                            if (a.getTime() == null) return 1;
                            if (b.getTime() == null) return -1;
                            return a.getTime().compareTo(b.getTime());
                        })
                .collect(Collectors.toList());
    }

    @Override
    public Map<String, Object> getProcessInstanceVariables(String processInstanceId) {
        return gateway.getProcessVariables(processInstanceId);
    }
}
