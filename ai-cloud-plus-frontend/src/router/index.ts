import {
  createRouter,
  createWebHistory,
  type RouteRecordRaw,
} from "vue-router";
import NProgress from "nprogress";
import "nprogress/nprogress.css";
import { useUserStore } from "@/stores/user";
import { usePermissionStore } from "@/stores/permission";

NProgress.configure({ showSpinner: false });

// 静态路由 - 包含 BaseLayout 作为父路由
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
    children: [], // 动态路由挂载到这里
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
  NProgress.start();
  const userStore = useUserStore();
  const permissionStore = usePermissionStore();

  if (!userStore.isLoggedIn) {
    return whiteList.includes(to.path) ? true : `/login?redirect=${to.fullPath}`;
  }

  // 如果已登录，跳过登录页
  if (to.path === "/login") {
    return "/";
  }

  // 加载菜单并注册路由 - 仅在未加载时执行
  if (!permissionStore.isLoaded && to.path !== "/login") {
    await userStore.fetchUserInfo();
    await permissionStore.generateRoutes();

    // 获取 BaseLayout 路由
    const baseLayout = router.getRoutes().find(r => r.name === "BaseLayout");
    if (baseLayout && baseLayout.children) {
      // 清空旧的子路由，避免重复
      baseLayout.children = [];
      
      // 添加新的子路由
      permissionStore.routes.forEach(route => {
        console.log("[注册路由]", route.path);
        router.addRoute("BaseLayout", route);
      });
    }

    // 跳转到第一个菜单 - 仅当当前在根路径或登录页时
    if (to.path === "/" || to.path === "/login") {
      const firstPath = permissionStore.getFirstMenuPath();
      // 确保有有效路由才跳转
      if (firstPath && firstPath !== "/") {
        return { path: firstPath, replace: true };
      }
    }
  }

  return true;
});

router.afterEach(() => {
  NProgress.done();
});

window.addEventListener("logout", () => {
  window.location.reload();
});

export default router;