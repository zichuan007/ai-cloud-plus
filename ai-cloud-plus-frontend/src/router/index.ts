import {
  createRouter,
  createWebHistory,
  type RouteRecordRaw,
} from "vue-router";
import NProgress from "nprogress";
import "nprogress/nprogress.css";
import { ElMessage } from "element-plus";
import { useUserStore } from "@/stores/user";
import { usePermissionStore } from "@/stores/permission";

console.log("=== 路由文件已加载 (最新版) ===");

NProgress.configure({ showSpinner: false });

const constantRoutes: RouteRecordRaw[] = [
  {
    path: "/login",
    name: "Login",
    component: () => import("@/views/auth/login/index.vue"),
  },
  {
    path: "/forgot-password",
    name: "ForgotPassword",
    component: () => import("@/views/auth/forgot-password/index.vue"),
  },
  {
    path: "/",
    name: "BaseLayout",
    component: () => import("@/layouts/default/index.vue"),
    children: [],
  },
  {
    path: "/:pathMatch(.*)*",
    name: "NotFound",
    component: () => import("@/views/error/404.vue"),
  },
];

const router = createRouter({
  history: createWebHistory(),
  routes: constantRoutes,
});

const whiteList = ["/login", "/forgot-password"];

router.beforeEach(async (to) => {
  console.log("[路由守卫] 触发导航 ->", to.path);
  const userStore = useUserStore();
  const permissionStore = usePermissionStore();

  console.log(
    "[路由守卫] 状态 -> 登录:",
    userStore.isLoggedIn,
    "路由已加载:",
    permissionStore.isLoaded,
  );

  if (!userStore.isLoggedIn) {
    console.warn("[路由守卫] 未登录，重定向到登录页");
    return whiteList.includes(to.path)
      ? true
      : `/login?redirect=${to.fullPath}`;
  }

  if (to.path === "/login") {
    return "/";
  }

  // 只有未加载时才执行
  if (!permissionStore.isLoaded) {
    console.log("[路由守卫] 开始加载用户信息和路由...");
    try {
      await userStore.fetchUserInfo();
      console.log("[路由守卫] 用户信息加载完成");

      await permissionStore.generateRoutes();
      console.log(
        "[路由守卫] 路由生成完成，数量:",
        permissionStore.routes.length,
      );

      permissionStore.routes.forEach((route) => {
        console.log("[注册路由] ->", route.path, route.name);
        router.addRoute("BaseLayout", route);
      });

      // 核心修复：路由注册成功后，才标记为已加载
      permissionStore.isLoaded = true;
      console.log("[路由守卫] 路由注册完毕，标记 isLoaded = true");

      // 打印当前所有路由，用于调试
      console.log(
        "[调试] 当前所有路由:",
        router.getRoutes().map((r) => ({ path: r.path, name: r.name })),
      );

      // 使用 router.replace 确保新路由生效后再导航
      console.log("[路由守卫] 准备重新导航到 ->", to.fullPath);
      return { path: to.fullPath, replace: true };
    } catch (error: any) {
      console.error("[路由守卫] 加载失败:", error);

      // 1. 提示用户具体错误原因
      const msg = error?.message || error?.toString() || "加载菜单失败";
      ElMessage.error(`路由初始化失败: ${msg}`);

      // 2. 延迟跳转，让用户看到错误
      setTimeout(() => {
        router.push(`/login?redirect=${to.fullPath}`);
      }, 1500);

      // 返回 false 阻止默认导航
      return false;
    }
  }

  console.log("[路由守卫] 放行");
  return true;
});

router.afterEach(() => {
  NProgress.done();
});

window.addEventListener("logout", () => {
  window.location.reload();
});

export default router;
