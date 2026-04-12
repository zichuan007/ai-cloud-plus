import { request } from "@/utils/request";
import type { MenuTree } from "@/types";

/** 获取菜单树 */
export function getMenuTree() {
  return request.get<MenuTree[]>("/api/menus/tree");
}

/** 获取当前用户菜单 */
export function getUserMenus() {
  return request.get<MenuTree[]>("/api/menus/user-menus");
}

/** 创建菜单 */
export function createMenu(data: any) {
  return request.post("/api/menus", data);
}

/** 更新菜单 */
export function updateMenu(id: number, data: any) {
  return request.put(`/api/menus/${id}`, data);
}

/** 删除菜单 */
export function deleteMenu(id: number) {
  return request.delete(`/api/menus/${id}`);
}
