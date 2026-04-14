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

// 静态路由
const constantRoutes: RouteRecordRaw[] = [
  {
    path: "/login",
    name: "Login",
    component: () => import("@/views/auth/login/index.vue"),
    meta: { title: "登录" },
  },
  {
    path: "/forgot-password",
    name: "ForgotPassword",
    component: () => import("@/views/auth/forgot-password/index.vue"),
    meta: { title: "忘记密码" },
  },
  {
    path: "/",
    name: "BaseLayout",
    component: () => import("@/layouts/default/index.vue"),
    redirect: "/rbac/users",
    children: [],
  },
  {
    path: "/:pathMatch(.*)*",
    name: "NotFound",
    component: () => import("@/views/error/404.vue"),
    meta: { title: "页面不存在" },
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
  const hasToken = userStore.isLoggedIn;

  // 未登录 → 登录页
  if (!hasToken) {
    return whiteList.includes(to.path)
      ? true
      : `/login?redirect=${to.fullPath}`;
  }

  // 已登录访问登录页 → 首页
  if (to.path === "/login") return "/";

  // 路由未加载 → 加载路由
  if (!permissionStore.isLoaded) {
    try {
      await userStore.fetchUserInfo();
      await permissionStore.generateRoutes();

      // 注册动态路由到 BaseLayout
      const baseLayout = router
        .getRoutes()
        .find((r) => r.name === "BaseLayout");
      if (baseLayout) {
        permissionStore.routes.forEach((route) => {
          router.addRoute("BaseLayout", route);
        });
      }

      sessionStorage.setItem("routesLoaded", "true");
      return { ...to, replace: true };
    } catch (error) {
      console.error("加载路由失败:", error);
      userStore.resetState();
      return `/login?redirect=${to.fullPath}`;
    }
  }

  return true;
});

router.afterEach(() => {
  NProgress.done();
});

// 监听登出事件
window.addEventListener("logout", () => {
  sessionStorage.removeItem("routesLoaded");
  window.location.reload();
});

export default router;
