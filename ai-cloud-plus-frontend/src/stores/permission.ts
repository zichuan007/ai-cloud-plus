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
    try {
      const result = await getPermissions();
      console.log("[权限菜单] 接口返回:", result);
      // 后端直接返回数组，兼容对象格式
      menus.value = Array.isArray(result) ? result : result.menus || [];
      console.log("[权限菜单] 菜单数量:", menus.value.length);
    } catch (e) {
      console.error("[权限菜单] 获取失败:", e);
      menus.value = [];
    }

    routes.value = transformMenusToRoutes(menus.value);
    isLoaded.value = true;

    console.log(
      "[最终路由]",
      routes.value.map((r) => ({ path: r.path, name: r.name })),
    );
  }

  function reset() {
    menus.value = [];
    routes.value = [];
    isLoaded.value = false;
  }

  function getFirstMenuPath(): string {
    // 确保返回的路径带有前导 /，以便 router.push 正确识别
    const path = routes.value[0]?.path;
    return path ? (path.startsWith("/") ? path : "/" + path) : "/";
  }

  return { menus, routes, isLoaded, generateRoutes, reset, getFirstMenuPath };
});

// 菜单转路由
function transformMenusToRoutes(menus: MenuTree[]): RouteRecordRaw[] {
  const modules = import.meta.glob("/src/views/**/*.vue");
  const allRoutes: RouteRecordRaw[] = [];

  // 递归处理：parentPath 累计父级路径
  function processMenu(menu: MenuTree, parentPath: string = "") {
    // 跳过按钮、隐藏、无路径
    if (menu.type === 3 || menu.visible === 0 || !menu.path) return;

    // 计算当前段路径（去掉前导 /）
    const currentPath = menu.path.startsWith("/")
      ? menu.path.slice(1)
      : menu.path;

    // 拼接完整路径
    const fullPath = parentPath ? `${parentPath}/${currentPath}` : currentPath;

    // 目录 (type=1) 或无 component：只递归子菜单，不添加路由
    if (menu.type === 1 || !menu.component) {
      if (menu.children?.length) {
        menu.children.forEach((child) => processMenu(child, fullPath));
      }
      return;
    }

    // 子路由 path 不带前导 /，确保作为 BaseLayout 的子路由注册
    const routePath = fullPath;

    // 匹配组件文件
    let component: any;
    const comp = menu.component;
    if (comp) {
      // 尝试多种路径格式
      const patterns = [
        comp + ".vue",
        comp + "/index.vue",
        "/src/views/" + comp + ".vue",
        "/src/views/" + comp + "/index.vue",
      ];
      const key = Object.keys(modules).find((k) =>
        patterns.some((p) => k.endsWith(p)),
      );
      if (key) {
        component = modules[key];
      } else {
        console.warn(`[路由] 未找到组件: ${comp}, 尝试路径:`, patterns);
      }
    }

    const route: any = {
      path: routePath,
      name: menu.name,
      meta: { title: menu.name, icon: menu.icon },
      component,
    };

    allRoutes.push(route);

    // 递归子菜单
    if (menu.children?.length) {
      menu.children.forEach((child) => processMenu(child, fullPath));
    }
  }

  menus.forEach((m) => processMenu(m, ""));
  return allRoutes;
}
