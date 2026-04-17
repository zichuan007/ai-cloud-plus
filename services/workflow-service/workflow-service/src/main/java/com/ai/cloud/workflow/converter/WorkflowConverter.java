package com.ai.cloud.workflow.converter;

import java.util.List;

import org.flowable.engine.RepositoryService;
import org.flowable.engine.TaskService;
import org.flowable.engine.history.HistoricProcessInstance;
import org.flowable.engine.repository.ProcessDefinition;
import org.flowable.task.api.Task;
import org.springframework.stereotype.Component;

import com.ai.cloud.workflow.api.vo.ProcessInstanceVO;
import com.ai.cloud.workflow.dao.entity.WfProcessInstancesView;
import com.ai.cloud.workflow.util.WorkflowDateConverter;

import lombok.RequiredArgsConstructor;

/**
 * 工作流模块转换器 负责 VO/DTO 与 Entity 之间的转换。
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-17
 */
@Component
@RequiredArgsConstructor
public class WorkflowConverter {

    private final RepositoryService repositoryService;
    private final TaskService taskService;

    /** 将流程实例 VO 转换为视图实体 */
    public WfProcessInstancesView toEntity(ProcessInstanceVO vo) {
        if (vo == null) {
            return null;
        }

        WfProcessInstancesView entity = new WfProcessInstancesView();
        entity.setProcessInstanceId(vo.getProcessInstanceId());
        entity.setProcessDefinitionKey(vo.getProcessDefinitionKey());
        entity.setProcessDefinitionName(vo.getProcessDefinitionName());
        entity.setInitiatorId(vo.getInitiatorId());
        entity.setInitiatorName(vo.getInitiatorName());
        entity.setBusinessKey(vo.getBusinessKey());
        entity.setBusinessDataSummary(vo.getBusinessDataSummary());
        entity.setCurrentTaskId(vo.getCurrentTaskId());
        entity.setCurrentTaskName(vo.getCurrentTaskName());
        entity.setCurrentAssigneeIds(vo.getCurrentAssigneeIds());
        entity.setCurrentAssigneeNames(vo.getCurrentAssigneeNames());
        entity.setStatus(vo.getStatus());
        entity.setStartTime(vo.getStartTime());
        entity.setEndTime(vo.getEndTime());
        entity.setDurationSeconds(vo.getDurationSeconds());
        entity.setPriority(vo.getPriority());
        entity.setProgressPercentage(vo.getProgressPercentage());
        return entity;
    }

    /** 将运行中的流程实例转换为 VO */
    public ProcessInstanceVO toRunningVO(org.flowable.engine.runtime.ProcessInstance entity) {
        if (entity == null) {
            return null;
        }

        ProcessInstanceVO vo =
                ProcessInstanceVO.builder()
                        .processInstanceId(entity.getId())
                        .processDefinitionKey(entity.getProcessDefinitionKey())
                        .businessKey(entity.getBusinessKey())
                        .startTime(WorkflowDateConverter.toLocalDateTime(entity.getStartTime()))
                        .build();

        ProcessDefinition processDefinition =
                repositoryService
                        .createProcessDefinitionQuery()
                        .processDefinitionId(entity.getProcessDefinitionId())
                        .singleResult();
        if (processDefinition != null) {
            vo.setProcessDefinitionName(processDefinition.getName());
        }

        Object initiatorId = entity.getProcessVariables().get("initiatorId");
        if (initiatorId != null) {
            try {
                vo.setInitiatorId(Long.parseLong(initiatorId.toString()));
            } catch (NumberFormatException e) {
                // 忽略格式错误
            }
        }
        Object initiatorName = entity.getProcessVariables().get("initiatorName");
        if (initiatorName != null) {
            vo.setInitiatorName(initiatorName.toString());
        }

        Object businessData = entity.getProcessVariables().get("businessData");
        if (businessData != null) {
            vo.setBusinessDataSummary(businessData.toString());
        }

        List<Task> tasks = taskService.createTaskQuery().processInstanceId(entity.getId()).list();
        if (!tasks.isEmpty()) {
            Task task = tasks.get(0);
            vo.setCurrentTaskId(task.getId());
            vo.setCurrentTaskName(task.getName());
            vo.setCurrentAssigneeIds(task.getAssignee());
        }

        return vo;
    }

    /** 将历史流程实例转换为 VO */
    public ProcessInstanceVO toHistoricVO(HistoricProcessInstance entity) {
        if (entity == null) {
            return null;
        }

        ProcessInstanceVO vo =
                ProcessInstanceVO.builder()
                        .processInstanceId(entity.getId())
                        .processDefinitionKey(entity.getProcessDefinitionKey())
                        .businessKey(entity.getBusinessKey())
                        .startTime(WorkflowDateConverter.toLocalDateTime(entity.getStartTime()))
                        .endTime(WorkflowDateConverter.toLocalDateTime(entity.getEndTime()))
                        .build();

        ProcessDefinition processDefinition =
                repositoryService
                        .createProcessDefinitionQuery()
                        .processDefinitionId(entity.getProcessDefinitionId())
                        .singleResult();
        if (processDefinition != null) {
            vo.setProcessDefinitionName(processDefinition.getName());
        }

        if (entity.getStartUserId() != null) {
            try {
                vo.setInitiatorId(Long.parseLong(entity.getStartUserId()));
            } catch (NumberFormatException e) {
                // 忽略格式错误
            }
        }

        if (entity.getStartTime() != null && entity.getEndTime() != null) {
            long duration = entity.getEndTime().getTime() - entity.getStartTime().getTime();
            vo.setDurationSeconds((int) (duration / 1000));
        }

        return vo;
    }
}
