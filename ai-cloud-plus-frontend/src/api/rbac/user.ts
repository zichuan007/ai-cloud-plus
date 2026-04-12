import { request } from "@/utils/request";
import type { PageResult, UserVO, UserCreateDTO, UserUpdateDTO } from "@/types";

/** 获取用户列表 */
export function getUserList(params: any) {
  const backendParams = {
    page: params.current || 1,
    pageSize: params.size || 10,
    username: params.username,
    status: params.status,
  };
  return request.get<PageResult<UserVO>>("/api/users/page", {
    params: backendParams,
  });
}

/** 获取用户详情 */
export function getUserDetail(id: number) {
  return request.get<UserVO>(`/api/users/${id}`);
}

/** 创建用户 */
export function createUser(data: UserCreateDTO) {
  return request.post("/api/users", data);
}

/** 更新用户 */
export function updateUser(id: number, data: UserUpdateDTO) {
  return request.put(`/api/users/${id}`, data);
}

/** 删除用户 */
export function deleteUser(id: number) {
  return request.delete(`/api/users/${id}`);
}

/** 批量删除用户 */
export function batchDeleteUsers(ids: number[]) {
  return request.post("/api/users/batch-delete", ids);
}

/** 重置用户密码 */
export function resetUserPassword(id: number, newPassword: string) {
  return request.put(`/api/users/${id}`, { password: newPassword } as any);
}

/** 分配角色 */
export function assignUserRoles(id: number, roleIds: number[]) {
  return request.put(`/api/users/${id}`, { roleIds } as any);
}
