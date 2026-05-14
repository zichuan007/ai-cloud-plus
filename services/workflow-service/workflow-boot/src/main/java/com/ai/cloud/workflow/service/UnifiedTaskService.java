package com.ai.cloud.workflow.service;

import java.util.List;

import com.ai.cloud.workflow.api.dto.QuickApproveRequest;
import com.ai.cloud.workflow.api.dto.TaskSyncRequest;
import com.ai.cloud.workflow.dao.entity.WfUnifiedTask;

/**
 * 统一待办服务接口
 *
 * @author libin
 * @version V2.1.0
 * @since 2026-05-04
 */
public interface UnifiedTaskService {

    /** 同步待办 */
    void syncTask(TaskSyncRequest request);

    /** 批量同步待办 */
    void batchSyncTasks(List<TaskSyncRequest> requests);

    /** 查询个人待办列表 */
    List<WfUnifiedTask> queryPendingTasks(String assigneeId, String appCode, int page, int size);

    /** 快捷审批 */
    void quickApprove(String appCode, String bizTaskId, QuickApproveRequest request);

    /** 取消待办 */
    void cancelTask(String appCode, String bizTaskId, String reason);
}
