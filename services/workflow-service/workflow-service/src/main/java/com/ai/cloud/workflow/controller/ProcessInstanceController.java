package com.ai.cloud.workflow.controller;

import java.time.LocalDateTime;
import java.util.List;

import javax.validation.Valid;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import com.ai.cloud.common.core.controller.BaseController;
import com.ai.cloud.common.core.response.EnhancedResult;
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

    /** 启动流程实例 */
    @PostMapping
    public EnhancedResult<String> initiateProcess(
            @RequestBody @Valid InitiateProcessRequest request) {
        // 设置发起人信息
        request.setInitiatorId(UserContextHolder.getCurrentUserId());
        request.setInitiatorName(UserContextHolder.getCurrentUsername());

        String processInstanceId = workflowCoreService.initiateProcess(request);
        return EnhancedResult.success(processInstanceId);
    }

    /** 查询流程实例列表 */
    @GetMapping
    public EnhancedResult<List<ProcessInstanceVO>> listProcessInstances(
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

        return EnhancedResult.successPage(processInstances, (long) processInstances.size(), 1, 10);
    }

    /** 查询流程实例详情 */
    @GetMapping("/{id}")
    public EnhancedResult<WfProcessInstancesView> getProcessInstanceDetail(
            @PathVariable String id) {
        WfProcessInstancesView detail = workflowCoreService.getProcessInstanceDetail(id);
        return EnhancedResult.success(detail);
    }

    /** 终止流程实例 */
    @PostMapping("/{id}/terminate")
    public EnhancedResult<Void> terminateProcess(
            @PathVariable String id, @RequestBody @Valid TerminateProcessRequest request) {
        request.setProcessInstanceId(id);
        request.setOperatorId(UserContextHolder.getCurrentUserId());
        request.setOperatorName(UserContextHolder.getCurrentUsername());

        workflowCoreService.terminateProcess(request);
        return EnhancedResult.success(null);
    }

    /** 回退流程实例 */
    @PostMapping("/{id}/rollback")
    public EnhancedResult<Void> rollbackProcess(
            @PathVariable String id, @RequestBody @Valid RollbackProcessRequest request) {
        request.setProcessInstanceId(id);
        request.setOperatorId(UserContextHolder.getCurrentUserId());
        request.setOperatorName(UserContextHolder.getCurrentUsername());

        workflowCoreService.rollbackProcess(request);
        return EnhancedResult.success(null);
    }
}
