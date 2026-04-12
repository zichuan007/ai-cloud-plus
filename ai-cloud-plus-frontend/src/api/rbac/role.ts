import { request } from "@/utils/request";
import type { PageResult, RoleVO, RoleCreateDTO } from "@/types";

/** 获取角色列表 */
export function getRoleList(params: any) {
  const backendParams = {
    page: params.current || 1,
    pageSize: params.size || 10,
    roleName: params.roleName,
    roleCode: params.roleCode,
    status: params.status,
  };
  return request.get<PageResult<RoleVO>>("/api/roles/page", {
    params: backendParams,
  });
}

/** 获取所有角色 */
export function getAllRoles() {
  return request.get<PageResult<RoleVO>>("/api/roles/page", {
    params: { page: 1, pageSize: 1000 },
  });
}

/** 获取角色详情 */
export function getRoleDetail(id: number) {
  return request.get<RoleVO>(`/api/roles/${id}`);
}

/** 创建角色 */
export function createRole(data: RoleCreateDTO) {
  return request.post("/api/roles", data);
}

/** 更新角色 */
export function updateRole(id: number, data: RoleCreateDTO) {
  return request.put(`/api/roles/${id}`, data);
}

/** 删除角色 */
export function deleteRole(id: number) {
  return request.delete(`/api/roles/${id}`);
}

/** 批量删除角色 */
export function batchDeleteRoles(ids: number[]) {
  return request.post("/api/roles/batch-delete", ids);
}

/** 分配权限 */
export function assignRolePermissions(id: number, menuIds: number[]) {
  return request.put(`/api/roles/${id}`, { menuIds } as any);
}

/** 分配用户 */
export function assignRoleUsers(id: number, userIds: number[]) {
  return request.put(`/api/roles/${id}`, { userIds } as any);
}
