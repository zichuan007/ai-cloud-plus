import { request } from "@/utils/request";
import type {
  DefinitionVO,
  InstanceVO,
  TodoTaskVO,
  ModelVO,
  WorkflowQueryParams,
  ModelCreateDTO,
  ModelUpdateDTO,
  TaskApproveDTO,
  TaskRejectDTO,
  TaskTransferDTO,
  ProcessStartDTO,
  ApprovalGroupCreateDTO,
  ApprovalGroupVO,
} from "@/types";

// ==================== 流程定义 ====================

/** 获取流程定义列表 */
export function getDefinitionList(params: WorkflowQueryParams) {
  return request.get<DefinitionVO[]>("/api/workflow/definitions", { params });
}

/** 部署流程 */
export function deployDefinition(file: File) {
  const formData = new FormData();
  formData.append("file", file);
  return request.post("/api/workflow/definitions/import", formData, {
    headers: { "Content-Type": "multipart/form-data" },
  });
}

/** 查看流程图 (返回 XML) */
export function getDefinitionDiagramXml(id: string) {
  return request.get(`/api/workflow/definitions/${id}/xml`);
}

/** 查看流程图 (返回 PNG 图片) */
export function getDefinitionDiagram(id: string) {
  return request.get(`/api/workflow/definitions/${id}/diagram`, {
    responseType: "blob",
  });
}

/** 挂起/激活流程 */
export function updateDefinitionStatus(id: string, status: number) {
  const action = status === 1 ? "activate" : "suspend";
  return request.put(`/api/workflow/definitions/${id}/status`, { action });
}

/** 删除流程 */
export function deleteDefinition(id: string) {
  return request.delete(`/api/workflow/definitions/${id}`);
}

// ==================== 流程实例 ====================

/** 获取流程实例列表 */
export function getInstanceList(params: WorkflowQueryParams) {
  const backendParams = {
    processDefinitionKey: params.processName,
    status: params.status,
    initiatorId: params.startUserId,
    startTime: params.startTime,
    endTime: params.endTime,
    tenantId: params.tenantId,
  };
  return request.get<InstanceVO[]>("/api/workflow/instances", {
    params: backendParams,
  });
}

/** 获取实例详情 */
export function getInstanceDetail(id: string) {
  return request.get(`/api/workflow/instances/${id}`);
}

/** 终止实例 */
export function terminateInstance(id: string, reason: string) {
  return request.post(`/api/workflow/instances/${id}/terminate`, { reason });
}

// ==================== 任务管理 ====================

/** 获取待办任务 */
export function getTodoTasks(params: WorkflowQueryParams) {
  const backendParams = {
    processDefinitionKey: params.processName,
    status: params.status,
    tenantId: params.tenantId,
  };
  return request.get<TodoTaskVO[]>("/api/workflow/tasks/pending", {
    params: backendParams,
  });
}

/** 获取已办任务 */
export function getDoneTasks(params: WorkflowQueryParams) {
  const backendParams = {
    processDefinitionKey: params.processName,
    approvalAction: params.result,
    tenantId: params.tenantId,
  };
  return request.get<TodoTaskVO[]>("/api/workflow/tasks/completed", {
    params: backendParams,
  });
}

/** 获取我发起的 */
export function getInitiatedTasks(params: WorkflowQueryParams) {
  const backendParams = {
    pageNum: params.current || 1,
    pageSize: params.size || 10,
    processDefinitionKey: params.processName,
    status: params.status,
    startTime: params.startTime,
    endTime: params.endTime,
  };
  return request.get<InstanceVO[]>("/api/workflow/history/instances", {
    params: backendParams,
  });
}

/** 审批任务 */
export function approveTask(
  taskId: string,
  comment: string,
  variables?: Record<string, any>,
) {
  return request.post(`/api/workflow/tasks/${taskId}/approve`, {
    taskId,
    comment,
    variables,
    tenantId: 1,
  } as TaskApproveDTO);
}

/** 驳回任务 */
export function rejectTask(
  taskId: string,
  comment: string,
  targetNodeId?: string,
) {
  return request.post(`/api/workflow/tasks/${taskId}/reject`, {
    taskId,
    comment,
    targetNodeId,
    tenantId: 1,
  } as TaskRejectDTO);
}

/** 转办任务 */
export function transferTask(
  taskId: string,
  targetUserId: number,
  comment: string,
) {
  return request.post(`/api/workflow/tasks/${taskId}/transfer`, {
    taskId,
    targetUserId,
    comment,
    tenantId: 1,
  } as TaskTransferDTO);
}

/** 获取任务表单 */
export function getTaskForm(taskId: string) {
  return request.get(`/api/workflow/tasks/${taskId}/form`);
}

/** 会签审批 */
export function cosignTask(
  taskId: string,
  comment: string,
  variables?: Record<string, any>,
) {
  return request.post(`/api/workflow/tasks/${taskId}/cosign`, {
    taskId,
    comment,
    variables,
    tenantId: 1,
  });
}

/** 获取审批历史 */
export function getApprovalHistory(instanceId: string) {
  return request.get(`/api/workflow/history/instance/${instanceId}/records`);
}

/** 获取用户流程统计 */
export function getUserProcessStatistics() {
  return request.get("/api/workflow/history/statistics/user");
}

/** 获取待办数量 */
export function getPendingCount(tenantId?: string) {
  return request.get<number>("/api/workflow/tasks/pending/count", {
    params: { tenantId },
  });
}

// ==================== 流程模型 ====================

/** 获取模型列表 */
export function getModelList(params: WorkflowQueryParams) {
  return request.get<ModelVO[]>("/api/workflow/models", { params });
}

/** 创建模型 */
export function createModel(data: ModelCreateDTO) {
  return request.post<string>("/api/workflow/models", data);
}

/** 更新模型 */
export function updateModel(id: string, data: ModelUpdateDTO) {
  return request.put(`/api/workflow/models/${id}`, data);
}

/** 保存模型 XML */
export function saveModelXml(id: string, xml: string) {
  return request.put(`/api/workflow/models/${id}/xml`, { xml });
}

/** 获取模型 XML */
export function getModelXml(id: string) {
  return request.get(`/api/workflow/models/${id}/xml`);
}

/** 删除模型 */
export function deleteModel(id: string) {
  return request.delete(`/api/workflow/models/${id}`);
}

/** 部署模型 */
export function deployModel(id: string) {
  return request.post(`/api/workflow/models/${id}/deploy`);
}

// ==================== 审批组 ====================

/** 获取审批组列表 */
export function getApprovalGroupList(params: WorkflowQueryParams) {
  return request.get<ApprovalGroupVO[]>("/api/workflow/approval-groups", {
    params,
  });
}

/** 创建审批组 */
export function createApprovalGroup(data: ApprovalGroupCreateDTO) {
  return request.post("/api/workflow/approval-groups", {
    groupName: data.name,
    groupCode: data.code,
    description: data.description,
    tenantId: data.tenantId ?? 1,
  });
}

/** 更新审批组 */
export function updateApprovalGroup(
  id: string,
  data: {
    name?: string;
    description?: string;
    memberIds?: number[];
  },
) {
  return request.put(`/api/workflow/approval-groups/${id}`, {
    groupName: data.name,
    description: data.description,
  });
}

/** 删除审批组 */
export function deleteApprovalGroup(id: string) {
  return request.delete(`/api/workflow/approval-groups/${id}`);
}

/** 添加组成员 */
export function addGroupMembers(groupId: string, userIds: number[]) {
  const members = userIds.map((userId) => ({
    memberType: "USER",
    memberId: userId,
  }));
  return request.post(
    `/api/workflow/approval-groups/${groupId}/members/batch`,
    members,
  );
}

/** 移除组成员 */
export function removeGroupMembers(groupId: string, userIds: number[]) {
  return request.delete(`/api/workflow/approval-groups/${groupId}/members`, {
    data: userIds,
  });
}

/** 获取审批组成员列表 */
export function getGroupMembers(groupId: string) {
  return request.get(`/api/workflow/approval-groups/${groupId}/members`);
}

/** 获取可选用户列表 */
export function getAvailableUsers() {
  return request.get("/api/users/available");
}

// ==================== 流程监控统计 ====================

/** 获取监控统计数据 */
export function getMonitorStatistics() {
  return request.get("/api/workflow/monitor/statistics");
}

/** 获取流程实例趋势 */
export function getInstanceTrend() {
  return request.get("/api/workflow/monitor/instance-trend");
}

/** 获取流程类型分布 */
export function getProcessTypeDistribution() {
  return request.get("/api/workflow/monitor/type-distribution");
}

/** 获取运行中流程 TOP 5 */
export function getTopRunningProcesses() {
  return request.get("/api/workflow/monitor/top-processes");
}

/** 获取超时任务列表 */
export function getTimeoutTasks() {
  return request.get("/api/workflow/monitor/timeout-tasks");
}

/** 获取效率分析数据 */
export function getEfficiencyAnalysis() {
  return request.get("/api/workflow/monitor/efficiency");
}

/** 获取瓶颈节点数据 */
export function getBottleneckNodes() {
  return request.get("/api/workflow/monitor/bottlenecks");
}

/** 获取部门审批效率排名 */
export function getDepartmentEfficiency() {
  return request.get("/api/workflow/monitor/department-efficiency");
}

/** 获取流程完成率趋势 */
export function getCompletionRateTrend() {
  return request.get("/api/workflow/monitor/completion-rate");
}

/** 获取流程节点耗时统计 */
export function getNodeDurationStatistics() {
  return request.get("/api/workflow/monitor/node-duration");
}

// ==================== 流程发起 ====================

/** 获取可发起的流程列表 */
export function getStartableProcesses() {
  return request.get("/api/workflow/processes/startable");
}

/** 启动流程实例 */
export function startProcess(data: ProcessStartDTO) {
  return request.post("/api/workflow/instances", {
    processDefinitionKey: data.processKey,
    businessKey: data.businessKey,
    variables: data.variables,
    tenantId: data.tenantId ?? 1,
  });
}

/** 回退流程 */
export function rollbackInstance(id: string, reason: string) {
  return request.post(`/api/workflow/instances/${id}/rollback`, { reason });
}

// ==================== 通知配置 ====================

/** 获取通知渠道列表 */
export function getNotificationChannels() {
  return request.get("/api/workflow/notification/channels");
}

/** 测试渠道连接 */
export function testNotificationChannel(
  channelCode: string,
  config: Record<string, any>,
) {
  return request.post("/api/workflow/notification/test-channel", {
    channelCode,
    config,
  });
}

/** 发送测试通知 */
export function sendTestNotification(
  channels: string[],
  configs: Record<string, any>,
) {
  return request.post("/api/workflow/notification/send-test", {
    channels,
    configs,
  });
}
