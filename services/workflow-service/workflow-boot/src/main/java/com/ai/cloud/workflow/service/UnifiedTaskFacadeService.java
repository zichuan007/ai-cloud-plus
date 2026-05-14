package com.ai.cloud.workflow.service;

import java.util.List;

import com.ai.cloud.workflow.api.vo.UnifiedTaskVO;

/**
 * 统一待办门面服务接口 负责聚合查询与审批动作路由分发
 *
 * @author libin
 * @version V2.1.0
 * @since 2026-05-04
 */
public interface UnifiedTaskFacadeService {

    /**
     * 查询统一待办列表 (聚合内部 + 外部)
     *
     * @param assigneeId 处理人 ID
     * @param appCode 过滤应用 (可选)
     * @param page 页码
     * @param size 页大小
     * @return 统一待办列表
     */
    List<UnifiedTaskVO> queryUnifiedPendingTasks(
            String assigneeId, String appCode, int page, int size);

    /**
     * 统一审批路由 根据任务来源自动分发到 Flowable 引擎 或 外部回调系统
     *
     * @param taskId 任务 ID
     * @param sourceType 来源类型 (INTERNAL/EXTERNAL)
     * @param appCode 来源应用 (仅外部任务需要)
     * @param action 审批动作 (APPROVE/REJECT)
     * @param comment 审批意见
     * @param operatorId 操作人 ID
     */
    void unifiedApprove(
            String taskId,
            String sourceType,
            String appCode,
            String action,
            String comment,
            String operatorId);
}
