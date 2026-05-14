package com.ai.cloud.workflow.gateway;

import java.util.List;

import com.ai.cloud.workflow.dao.entity.WfUnifiedTask;

/**
 * 统一待办网关接口 隔离业务系统接入细节，提供标准化读写能力
 *
 * @author libin
 * @version V2.1.0
 * @since 2026-05-04
 */
public interface UnifiedTaskGateway {

    /**
     * 同步待办 (创建/更新)
     *
     * @param task 待办任务实体
     */
    void syncTask(WfUnifiedTask task);

    /**
     * 批量同步待办
     *
     * @param tasks 待办任务列表
     */
    void batchSyncTasks(List<WfUnifiedTask> tasks);

    /**
     * 查询个人待办列表
     *
     * @param assigneeId 处理人 ID
     * @param appCode 来源应用编码 (可选)
     * @param page 页码
     * @param size 页大小
     * @return 待办任务列表
     */
    List<WfUnifiedTask> queryPendingTasks(String assigneeId, String appCode, int page, int size);

    /**
     * 快捷审批
     *
     * @param appCode 来源应用编码
     * @param bizTaskId 业务任务 ID
     * @param action 审批动作
     * @param comment 审批意见
     * @param operatorId 操作人 ID
     */
    void quickApprove(
            String appCode, String bizTaskId, String action, String comment, String operatorId);

    /**
     * 取消待办 (业务系统撤回)
     *
     * @param appCode 来源应用编码
     * @param bizTaskId 业务任务 ID
     * @param reason 取消原因
     */
    void cancelTask(String appCode, String bizTaskId, String reason);
}
