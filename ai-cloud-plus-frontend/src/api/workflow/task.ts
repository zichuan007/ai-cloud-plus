import { request } from '@/utils/request';

/** 查询个人待办 */
export function getPersonalTasks(params: any) {
  return request.get('/workflow/tasks/pending', { params });
}

/** 查询组待办 */
export function getGroupTasks(params: any) {
  return request.get('/workflow/tasks/group-todo', { params });
}

/** 签收任务 */
export function claimTask(taskId: string) {
  return request.post(`/workflow/tasks/${taskId}/claim`);
}

/** 退回组池 */
export function unclaimTask(taskId: string) {
  return request.post(`/workflow/tasks/${taskId}/unclaim`);
}

/** 一键审批 */
export function approveOneClick(taskId: string, data?: any) {
  return request.post(`/workflow/tasks/${taskId}/approve-one-click`, data);
}

/** 审批通过 (原有) */
export function approveTask(taskId: string, data: any) {
  return request.post(`/workflow/tasks/${taskId}/approve`, data);
}

/** 驳回 (原有) */
export function rejectTask(taskId: string, data: any) {
  return request.post(`/workflow/tasks/${taskId}/reject`, data);
}
