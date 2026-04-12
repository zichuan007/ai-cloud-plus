import {
  createRouter,
  createWebHistory,
  type RouteRecordRaw,
} from "vue-router";
import NProgress from "nprogress";
import "nprogress/nprogress.css";
import { useUserStore } from "@/stores/user";
import { transformMenuToRoutes } from "@/utils/generateRoutes";
import { getPermissions } from "@/api/auth";

NProgress.configure({ showSpinner: false });

// 静态路由 (无需权限)
const constantRoutes: RouteRecordRaw[] = [
  {
    path: "/login",
    name: "Login",
    component: () => import("@/views/auth/login/index.vue"),
    meta: { title: "登录", requiresAuth: false },
  },
  {
    path: "/forgot-password",
    name: "ForgotPassword",
    component: () => import("@/views/auth/forgot-password/index.vue"),
    meta: { title: "忘记密码", requiresAuth: false },
  },
  {
    path: "/403",
    name: "Forbidden",
    component: () => import("@/views/error/403.vue"),
    meta: { title: "无权限", requiresAuth: false },
  },
  {
    path: "/500",
    name: "ServerError",
    component: () => import("@/views/error/500.vue"),
    meta: { title: "服务器错误", requiresAuth: false },
  },
  // 404 必须放在最后面，动态路由添加后再添加此路由
];

// 基础布局路由 (占位，子路由由后端动态生成)
export const baseLayoutRoute: RouteRecordRaw = {
  path: "/",
  component: () => import("@/layouts/default/index.vue"),
  redirect: "/dashboard",
  children: [], // 动态填充
};

const router = createRouter({
  history: createWebHistory(),
  routes: [...constantRoutes, baseLayoutRoute],
});

// 白名单路由
const whiteList = ["/login", "/forgot-password", "/403", "/404", "/500"];

// 标记是否已加载动态路由
let hasAddedDynamicRoutes = false;

router.beforeEach(async (to, _from, next) => {
  NProgress.start();

  const userStore = useUserStore();
  const hasToken = userStore.isLoggedIn;

  if (hasToken) {
    if (to.path === "/login") {
      next({ path: "/" });
    } else {
      // 首次进入，加载动态路由
      if (!hasAddedDynamicRoutes) {
        try {
          // 1. 获取用户信息和权限菜单
          await userStore.fetchUserInfo();
          const { menus } = await getPermissions();

          // 2. 转换并添加动态路由
          const dynamicRoutes = transformMenuToRoutes(menus || []);
          dynamicRoutes.forEach((route) => {
            router.addRoute(baseLayoutRoute.name!, route);
          });

          // 3. 添加 404 兜底路由
          router.addRoute({
            path: "/:pathMatch(.*)*",
            name: "NotFound",
            component: () => import("@/views/error/404.vue"),
            meta: { title: "页面不存在", requiresAuth: false },
          });

          hasAddedDynamicRoutes = true;

          // 4. 重新导航到目标地址 (确保路由已注册)
          next({ ...to, replace: true });
        } catch (error) {
          console.error("加载动态路由失败:", error);
          userStore.resetState();
          next(`/login?redirect=${to.path}`);
        }
      } else {
        next();
      }
    }
  } else {
    if (whiteList.includes(to.path)) {
      next();
    } else {
      next(`/login?redirect=${to.path}`);
    }
  }
});

// 监听登出事件，重置标记
window.addEventListener("logout", () => {
  hasAddedDynamicRoutes = false;
  // 重新加载页面以清除路由状态
  window.location.reload();
});

router.afterEach(() => {
  NProgress.done();
});

export default router;
