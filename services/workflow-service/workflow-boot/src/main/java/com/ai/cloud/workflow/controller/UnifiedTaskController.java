package com.ai.cloud.workflow.controller;

import java.util.List;

import javax.validation.Valid;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ai.cloud.common.core.response.EnhancedResult;
import com.ai.cloud.workflow.api.dto.QuickApproveRequest;
import com.ai.cloud.workflow.api.dto.TaskSyncRequest;
import com.ai.cloud.workflow.api.vo.UnifiedTaskVO;
import com.ai.cloud.workflow.service.UnifiedTaskFacadeService;
import com.ai.cloud.workflow.service.UnifiedTaskService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 统一待办中心控制器 提供多系统待办聚合、同步、快捷审批等 API
 *
 * @author libin
 * @version V2.1.0
 * @since 2026-05-04
 */
@Slf4j
@RestController
@RequestMapping("/api/unified")
@RequiredArgsConstructor
public class UnifiedTaskController {

    private final UnifiedTaskService unifiedTaskService;
    private final UnifiedTaskFacadeService unifiedTaskFacadeService;

    /** 同步待办 (业务系统调用) */
    @PostMapping("/tasks/sync")
    public EnhancedResult<Void> syncTask(@RequestBody @Valid TaskSyncRequest request) {
        unifiedTaskService.syncTask(request);
        return EnhancedResult.success();
    }

    /** 批量同步待办 */
    @PostMapping("/tasks/batch-sync")
    public EnhancedResult<Void> batchSyncTasks(@RequestBody @Valid List<TaskSyncRequest> requests) {
        unifiedTaskService.batchSyncTasks(requests);
        return EnhancedResult.success();
    }

    /** 取消待办 (业务系统撤回) */
    @PostMapping("/tasks/{bizTaskId}/cancel")
    public EnhancedResult<Void> cancelTask(
            @PathVariable String bizTaskId,
            @RequestParam String appCode,
            @RequestParam String reason) {
        unifiedTaskService.cancelTask(appCode, bizTaskId, reason);
        return EnhancedResult.success();
    }

    /** 查询统一待办列表 (前端调用 - 聚合内部 + 外部) */
    @GetMapping("/tasks/pending")
    public EnhancedResult<List<UnifiedTaskVO>> queryUnifiedPendingTasks(
            @RequestParam String assigneeId,
            @RequestParam(required = false) String appCode,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return EnhancedResult.success(
                unifiedTaskFacadeService.queryUnifiedPendingTasks(assigneeId, appCode, page, size));
    }

    /** 统一审批 (前端调用 - 智能路由) */
    @PostMapping("/tasks/{taskId}/approve")
    public EnhancedResult<Void> unifiedApprove(
            @PathVariable String taskId,
            @RequestParam String sourceType,
            @RequestParam(required = false) String appCode,
            @RequestBody @Valid QuickApproveRequest request) {
        unifiedTaskFacadeService.unifiedApprove(
                taskId,
                sourceType,
                appCode,
                request.getAction(),
                request.getComment(),
                request.getOperatorId());
        return EnhancedResult.success();
    }
}
