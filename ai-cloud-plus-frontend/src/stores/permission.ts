import { defineStore } from "pinia";
import { ref } from "vue";
import type { RouteRecordRaw } from "vue-router";
import type { MenuTree } from "@/types";
import { getPermissions } from "@/api/auth";

export const usePermissionStore = defineStore("permission", () => {
  const menus = ref<MenuTree[]>([]);
  const routes = ref<RouteRecordRaw[]>([]);
  const isLoaded = ref(false);

  async function generateRoutes() {
    const { menus: menuData } = await getPermissions();
    console.log(
      "[权限菜单] 后端返回的菜单数据:",
      JSON.stringify(menuData, null, 2),
    );
    console.log("[权限菜单] 菜单层级分析:");
    menuData.forEach((m, idx) => {
      console.log(
        `  [${idx}] ${m.name} (id:${m.id}, parentId:${m.parentId}) -> children: ${m.children?.length || 0}`,
      );
      m.children?.forEach((c, cIdx) => {
        console.log(
          `      [${idx}.${cIdx}] ${c.name} (id:${c.id}, parentId:${c.parentId})`,
        );
      });
    });
    menus.value = menuData;
    routes.value = transformMenusToRoutes(menuData);
    console.log("[权限路由] 生成的路由结构:");
    routes.value.forEach((r, idx) => {
      console.log(
        `  [${idx}] ${String(r.name)} -> path: ${r.path}, children: ${r.children?.length || 0}`,
      );
      r.children?.forEach((c, cIdx) => {
        console.log(
          `      [${idx}.${cIdx}] ${String(c.name)} -> path: ${c.path}`,
        );
      });
    });
    isLoaded.value = true;
  }

  function reset() {
    menus.value = [];
    routes.value = [];
    isLoaded.value = false;
  }

  return { menus, routes, isLoaded, generateRoutes, reset };
});

// 菜单转路由
function transformMenusToRoutes(menus: MenuTree[]): RouteRecordRaw[] {
  const modules = import.meta.glob("/src/views/**/*.vue");

  function toRoute(menu: MenuTree): RouteRecordRaw | null {
    // 跳过按钮、隐藏、无路径
    if (menu.type === 3 || menu.visible === 0 || !menu.path) return null;

    // 路径处理规则：
    // - 所有路由都作为 BaseLayout 的子路由注册
    // - 根菜单 (parentId === 0)：使用相对路径，如 rbac
    // - 子菜单：使用相对路径，如 users（Vue Router 会自动拼接成 /rbac/users）
    // - 如果后端直接返回完整路径（以 / 开头），则去掉前缀
    const path = menu.path.startsWith("/")
      ? menu.path.slice(1)
      : menu.path;

    let component: any;
    if (menu.component && menu.component !== "Layout") {
      // 使用模糊匹配，兼容 ./src/views/ 和 /src/views/ 前缀
      const targetKey = Object.keys(modules).find((k) =>
        k.endsWith(`${menu.component}.vue`),
      );
      component = targetKey ? modules[targetKey] : undefined;
    }

    // 关键修复：父菜单没有 component 时，使用 ParentView 而非 Layout
    // 因为路由已经注册在 BaseLayout 下，不需要再嵌套 Layout
    if (!component && menu.children?.length) {
      // 使用一个简单的容器组件，避免双重 Layout 嵌套
      component = { render: () => null };
    }

    const route: any = {
      path,
      name: String(menu.name || path.replace(/\//g, "_").replace(/^_/, "")),
      meta: {
        title: menu.name,
        icon: menu.icon,
        keepAlive: menu.keepAlive === 1,
      },
      component,
    };

    // 递归子菜单
    if (menu.children?.length) {
      const children = menu.children
        .map((c) => toRoute(c))
        .filter((r): r is RouteRecordRaw => r !== null);

      if (children.length) {
        route.children = children;
      }
    }

    console.log(
      `[路由注册] ${menu.name} -> path: ${path}, component: ${component ? "✓" : "✗"}, children: ${menu.children?.length || 0}`,
    );
    return route;
  }

  return menus
    .map((m) => toRoute(m))
    .filter((r): r is RouteRecordRaw => r !== null);
}
