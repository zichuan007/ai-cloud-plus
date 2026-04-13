import type { RouteRecordRaw } from "vue-router";
import Layout from "@/layouts/default/index.vue";

// Vite 动态导入 views 目录下所有 Vue 组件
const modules = import.meta.glob("@/views/**/*.vue");

/**
 * 将后端返回的菜单树转换为 Vue Router 路由配置
 * @param menuTree 后端菜单树
 * @returns Vue Router 路由数组
 */
export function transformMenuToRoutes(
  menuTree: any[],
  isRoot: boolean = true,
): RouteRecordRaw[] {
  const routes: RouteRecordRaw[] = [];

  menuTree.forEach((menu) => {
    // 跳过隐藏菜单 (visible=0 表示隐藏)
    if (menu.visible === 0) return;
    // 跳过按钮类型 (type=3 不生成路由)
    if (menu.type === 3) return;
    // 跳过无 path 的菜单
    if (!menu.path) return;

    const componentPath = menu.component;
    let routeComponent: any;

    if (componentPath === "Layout" || !componentPath) {
      routeComponent = Layout;
    } else {
      // 匹配组件路径，兼容 ./src/views/ 和 /src/views/ 前缀
      const targetPath = Object.keys(modules).find((key) =>
        key.endsWith(`${componentPath}.vue`)
      );
      routeComponent = targetPath ? modules[targetPath] : undefined;
    }

    if (!routeComponent) {
      console.warn(`[路由警告] 未找到组件: ${componentPath}，请检查菜单配置`);
      return;
    }

    // 顶级路由必须以 "/" 开头
    const routePath =
      isRoot && !menu.path.startsWith("/") ? `/${menu.path}` : menu.path;

    const route: RouteRecordRaw = {
      path: routePath,
      name: menu.name || menu.path.replace(/\//g, "_"),
      component: routeComponent,
      meta: {
        title: menu.title || menu.name,
        icon: menu.icon,
        roles: menu.roles || [],
        permissions: menu.permissions || [],
      },
      // 递归处理子路由（子路由使用相对路径）
      children:
        menu.children && menu.children.length > 0
          ? transformMenuToRoutes(menu.children, false)
          : [],
    };

    routes.push(route);
  });

  return routes;
}
