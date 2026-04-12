import type { RouteRecordRaw } from "vue-router";
import type { MenuTree } from "@/types";

// 组件映射表
const componentMap: Record<string, () => Promise<any>> = {
  "dashboard/index": () => import("@/views/dashboard/index.vue"),
  "rbac/users/index": () => import("@/views/rbac/users/index.vue"),
  "rbac/roles/index": () => import("@/views/rbac/roles/index.vue"),
  "rbac/menus/index": () => import("@/views/rbac/menus/index.vue"),
  "rbac/departments/index": () => import("@/views/rbac/departments/index.vue"),
  "workflow/definitions/index": () =>
    import("@/views/workflow/definitions/index.vue"),
  "workflow/instances/index": () =>
    import("@/views/workflow/instances/index.vue"),
  "workflow/tasks/todo/index": () =>
    import("@/views/workflow/tasks/todo/index.vue"),
  "workflow/tasks/done/index": () =>
    import("@/views/workflow/tasks/done/index.vue"),
  "workflow/tasks/initiated/index": () =>
    import("@/views/workflow/tasks/initiated/index.vue"),
  "workflow/tasks/handle/index": () =>
    import("@/views/workflow/tasks/handle/index.vue"),
};

/**
 * 根据后端返回的菜单树生成路由
 */
export function generateRoutes(menus: MenuTree[]): RouteRecordRaw[] {
  const routes: RouteRecordRaw[] = [];

  for (const menu of menus) {
    if (menu.status !== 1) continue; // 跳过停用的菜单

    const route = menuToRoutes(menu);
    if (route) {
      routes.push(route);
    }
  }

  return routes;
}

/**
 * 将单个菜单转换为路由
 * @param menu 菜单数据
 * @param isRoot 是否为顶级路由（顶级路由必须以 "/" 开头）
 */
function menuToRoutes(
  menu: MenuTree,
  isRoot: boolean = true,
): RouteRecordRaw | null {
  if (menu.type === 3) return null; // 按钮类型不生成路由

  // 处理路径：顶级路由必须以 "/" 开头，子路由可以相对路径
  let routePath = menu.path || `/${menu.id}`;
  if (isRoot && !routePath.startsWith("/")) {
    routePath = "/" + routePath;
  }

  const route = {
    path: routePath,
    name: menu.name,
    redirect: (menu as any).redirect || undefined,
    component: menu.component ? componentMap[menu.component] : undefined,
    meta: {
      title: menu.name,
      icon: menu.icon,
      requiresAuth: true,
      hidden: menu.visible === 0,
      keepAlive: menu.keepAlive === 1,
      permissions: menu.permission ? [menu.permission] : [],
    },
  } as RouteRecordRaw;

  if (menu.children && menu.children.length > 0) {
    // 子路由使用相对路径（不以 "/" 开头）
    route.children = menu.children
      .map((child) => menuToRoutes(child, false))
      .filter((r): r is RouteRecordRaw => r !== null);
  }

  return route;
}
