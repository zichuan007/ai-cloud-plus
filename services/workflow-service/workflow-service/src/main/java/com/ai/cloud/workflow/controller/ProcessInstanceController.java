package com.ai.cloud.workflow.controller;

import java.time.LocalDateTime;
import java.util.List;

import javax.validation.Valid;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import com.ai.cloud.common.core.controller.BaseController;
import com.ai.cloud.common.core.response.MultiResponse;
import com.ai.cloud.common.core.response.SingleResponse;
import com.ai.cloud.common.security.util.UserContextHolder;
import com.ai.cloud.workflow.api.vo.InitiateProcessRequest;
import com.ai.cloud.workflow.api.vo.ProcessInstanceVO;
import com.ai.cloud.workflow.api.vo.RollbackProcessRequest;
import com.ai.cloud.workflow.api.vo.TerminateProcessRequest;
import com.ai.cloud.workflow.dao.entity.WfProcessInstancesView;
import com.ai.cloud.workflow.service.WorkflowCoreService;
import com.ai.cloud.workflow.service.WorkflowQueryService;

/**
 * 流程实例控制器 提供流程实例的统一入口，通过processDefinitionKey区分不同模型
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-03
 */
@RestController
@RequestMapping("/workflow/instances")
public class ProcessInstanceController extends BaseController {

    private final WorkflowCoreService workflowCoreService;
    private final WorkflowQueryService workflowQueryService;

    public ProcessInstanceController(
            WorkflowCoreService workflowCoreService, WorkflowQueryService workflowQueryService) {
        this.workflowCoreService = workflowCoreService;
        this.workflowQueryService = workflowQueryService;
    }

    /** 启动流程实例 统一接口，通过processDefinitionKey区分不同模型 支持：fwoBuildingLevel(项目等级评定)、preApproval(合同预审)等 */
    @PostMapping
    public SingleResponse<String> initiateProcess(
            @RequestBody @Valid InitiateProcessRequest request) {
        // 设置发起人信息
        request.setInitiatorId(UserContextHolder.getCurrentUserId());
        request.setInitiatorName(UserContextHolder.getCurrentUsername());

        String processInstanceId = workflowCoreService.initiateProcess(request);
        return SingleResponse.success(processInstanceId);
    }

    /** 查询流程实例列表 统一接口，支持按流程定义KEY筛选 */
    @GetMapping
    public MultiResponse<ProcessInstanceVO> listProcessInstances(
            @RequestParam(required = false) String processDefinitionKey,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long initiatorId,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
                    LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
                    LocalDateTime endTime,
            @RequestParam(required = false) String businessKey,
            @RequestParam(defaultValue = "1") Long tenantId) {

        List<ProcessInstanceVO> processInstances =
                workflowQueryService.queryProcessInstances(
                        processDefinitionKey,
                        status,
                        initiatorId,
                        startTime,
                        endTime,
                        businessKey,
                        tenantId);

        return MultiResponse.success(processInstances, (long) processInstances.size(), 1, 10);
    }

    /** 查询流程实例详情 获取指定流程实例的详细信息 */
    @GetMapping("/{id}")
    public SingleResponse<WfProcessInstancesView> getProcessInstanceDetail(
            @PathVariable String id) {
        WfProcessInstancesView detail = workflowCoreService.getProcessInstanceDetail(id);
        return SingleResponse.success(detail);
    }

    /** 终止流程实例 强制终止流程实例，不再继续执行后续节点 */
    @PostMapping("/{id}/terminate")
    public SingleResponse<Void> terminateProcess(
            @PathVariable String id, @RequestBody @Valid TerminateProcessRequest request) {
        request.setProcessInstanceId(id);
        request.setOperatorId(UserContextHolder.getCurrentUserId());
        request.setOperatorName(UserContextHolder.getCurrentUsername());

        workflowCoreService.terminateProcess(request);
        return SingleResponse.success(null);
    }

    /** 回退流程实例 将流程实例回退到指定节点 */
    @PostMapping("/{id}/rollback")
    public SingleResponse<Void> rollbackProcess(
            @PathVariable String id, @RequestBody @Valid RollbackProcessRequest request) {
        request.setProcessInstanceId(id);
        request.setOperatorId(UserContextHolder.getCurrentUserId());
        request.setOperatorName(UserContextHolder.getCurrentUsername());

        workflowCoreService.rollbackProcess(request);
        return SingleResponse.success(null);
    }
}
