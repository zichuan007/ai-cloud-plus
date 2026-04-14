import { request } from "@/utils/request";
import type { DepartmentTree } from "@/types";

/** 获取当前用户部门树 */
export function getDepartmentTree() {
  return request.get<DepartmentTree[]>("/depts/tree");
}

/** 创建部门 */
export function createDepartment(data: any) {
  return request.post("/depts", data);
}

/** 更新部门 */
export function updateDepartment(id: number, data: any) {
  return request.put(`/depts/${id}`, data);
}

/** 删除部门 */
export function deleteDepartment(id: number) {
  return request.delete(`/depts/${id}`);
}

/** 批量删除部门 */
export function batchDeleteDepartments(ids: number[]) {
  return request.post("/depts/batch-delete", ids);
}
