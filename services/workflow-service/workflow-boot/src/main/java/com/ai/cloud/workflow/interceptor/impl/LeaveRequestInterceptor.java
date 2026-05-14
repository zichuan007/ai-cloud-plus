package com.ai.cloud.workflow.interceptor.impl;

import org.springframework.stereotype.Component;

import com.ai.cloud.workflow.interceptor.ProcessTaskInterceptor;
import com.ai.cloud.workflow.interceptor.TaskContext;

import lombok.extern.slf4j.Slf4j;

/**
 * 请假流程定制拦截器示例 仅对 processDefinitionKey = "leave_request" 生效
 *
 * @author libin
 * @version V1.0
 * @since 2026-05-02
 */
@Slf4j
@Component
public class LeaveRequestInterceptor implements ProcessTaskInterceptor {

    @Override
    public String supportedProcessDefinitionKey() {
        return "leave_request";
    }

    @Override
    public void onTaskCreate(TaskContext context) {
        log.info(
                "【请假流程】定制任务创建逻辑，taskId={}, node={}",
                context.getTaskId(),
                context.getTaskDefinitionKey());
        // 定制逻辑示例：
        // 1. 校验请假天数是否超过阈值
        // 2. 发送钉钉/企微通知给 HR
        // 3. 根据请假类型设置特殊流程变量
    }

    @Override
    public void onTaskComplete(TaskContext context) {
        log.info("【请假流程】定制任务完成逻辑，taskId={}", context.getTaskId());
        // 定制逻辑示例：
        // 1. 更新考勤系统
        // 2. 计算请假天数扣减
        // 3. 通知 HR 备案
    }

    @Override
    public int order() {
        return 100;
    }
}
