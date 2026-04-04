package com.ai.cloud.workflow.api.client;

import org.springframework.cloud.openfeign.FeignClient;

/**
 * 工作流服务Feign客户端接口 用于其他服务远程调用工作流服务提供的功能 提供的功能包括： - 流程启动、审批、回退、终止等核心操作 - 流程实例查询、任务查询 - 审批记录查询 -
 * 用户待办任务、已办任务查询
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@FeignClient(name = "workflow-service", path = "/workflow")
public interface IWorkflowClient {}
