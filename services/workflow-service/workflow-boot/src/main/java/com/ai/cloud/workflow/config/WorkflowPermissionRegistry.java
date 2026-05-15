package com.ai.cloud.workflow.config;

import java.util.Arrays;
import java.util.List;

import org.springframework.stereotype.Component;

import com.ai.cloud.common.security.permission.PermissionMapping;
import com.ai.cloud.common.security.permission.PermissionRegistry;

/**
 * Workflow 服务权限注册表 集中声明本服务所有受保护接口的 URL→权限映射
 *
 * <p>未在此注册的接口默认放行（登录即可访问），如可发起流程列表、个人待办等
 *
 * <p>/api/unified/tasks/** 由 TaskSyncAuthInterceptor 独立校验 appCode+token，不走本注册表
 *
 * @author libin
 * @version V1.0
 * @since 2026-05-15
 */
@Component
public class WorkflowPermissionRegistry implements PermissionRegistry {

    @Override
    public List<PermissionMapping> getMappings() {
        return Arrays.asList(
                // ==================== 流程模型管理（管理员） ====================
                new PermissionMapping("/workflow/models", "GET", "wf:model:list"),
                new PermissionMapping("/workflow/models", "POST", "wf:model:add"),
                new PermissionMapping("/workflow/models/{modelId}", "GET", "wf:model:list"),
                new PermissionMapping("/workflow/models/{modelId}", "PUT", "wf:model:edit"),
                new PermissionMapping("/workflow/models/{modelId}", "DELETE", "wf:model:delete"),
                new PermissionMapping("/workflow/models/{modelId}/xml", "GET", "wf:model:list"),
                new PermissionMapping("/workflow/models/{modelId}/xml", "PUT", "wf:model:edit"),
                new PermissionMapping("/workflow/models/import", "POST", "wf:model:add"),
                new PermissionMapping(
                        "/workflow/models/{modelId}/deploy", "POST", "wf:model:deploy"),

                // ==================== 流程监控（管理员） ====================
                new PermissionMapping("/workflow/monitor/statistics", "GET", "wf:monitor:view"),
                new PermissionMapping("/workflow/monitor/instance-trend", "GET", "wf:monitor:view"),
                new PermissionMapping(
                        "/workflow/monitor/type-distribution", "GET", "wf:monitor:view"),
                new PermissionMapping("/workflow/monitor/top-processes", "GET", "wf:monitor:view"),
                new PermissionMapping("/workflow/monitor/timeout-tasks", "GET", "wf:monitor:view"),
                new PermissionMapping("/workflow/monitor/efficiency", "GET", "wf:monitor:view"),
                new PermissionMapping("/workflow/monitor/bottlenecks", "GET", "wf:monitor:view"),
                new PermissionMapping(
                        "/workflow/monitor/department-efficiency", "GET", "wf:monitor:view"),
                new PermissionMapping(
                        "/workflow/monitor/completion-rate", "GET", "wf:monitor:view"),
                new PermissionMapping("/workflow/monitor/node-duration", "GET", "wf:monitor:view"),
                new PermissionMapping(
                        "/workflow/monitor/instance/{instanceId}/snapshot",
                        "GET",
                        "wf:monitor:view"));
    }
}
