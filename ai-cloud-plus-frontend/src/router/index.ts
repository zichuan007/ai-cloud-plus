import {
  createRouter,
  createWebHistory,
  type RouteRecordRaw,
} from "vue-router";
import NProgress from "nprogress";
import "nprogress/nprogress.css";
import { useUserStore } from "@/stores/user";
import { getPermissions } from "@/api/auth";

NProgress.configure({ showSpinner: false });

// 静态路由（不需要登录）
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
];

const router = createRouter({
  history: createWebHistory(),
  routes: constantRoutes,
});

const whiteList = ["/login", "/forgot-password"];

router.beforeEach(async (to, _from, next) => {
  NProgress.start();

  const userStore = useUserStore();
  const hasToken = userStore.isLoggedIn;

  // 已登录访问登录页，跳转到首页
  if (hasToken && to.path === "/login") {
    next({ path: "/" });
    return;
  }

  // 未登录访问需要权限的页面，跳转到登录页
  if (!hasToken && !whiteList.includes(to.path)) {
    next(`/login?redirect=${encodeURIComponent(to.fullPath)}`);
    return;
  }

  // 已登录且动态路由未加载
  if (hasToken && !sessionStorage.getItem("routesLoaded")) {
    try {
      await userStore.fetchUserInfo();
      const { menus } = await getPermissions();

      // 添加布局路由
      router.addRoute({
        path: "/",
        name: "BaseLayout",
        component: () => import("@/layouts/default/index.vue"),
        redirect: "/dashboard",
        children: buildRoutes(menus || []),
      });

      // 添加 404 路由
      router.addRoute({
        path: "/:pathMatch(.*)*",
        name: "NotFound",
        component: () => import("@/views/error/404.vue"),
        meta: { title: "页面不存在" },
      });

      sessionStorage.setItem("routesLoaded", "true");

      // 重新导航到目标路由
      next({ ...to, replace: true });
    } catch (error) {
      console.error("加载路由失败:", error);
      userStore.resetState();
      next(`/login?redirect=${to.fullPath}`);
    }
    return;
  }

  next();
});

function buildRoutes(menus: any[]): RouteRecordRaw[] {
  const modules = import.meta.glob("/src/views/**/*.vue");

  function toRoute(menu: any): RouteRecordRaw | null {
    if (menu.type === 3 || menu.visible === 0 || !menu.path) {
      return null;
    }

    const path = menu.path.startsWith("/") ? menu.path : `/${menu.path}`;

    let component: any;
    if (menu.component && menu.component !== "Layout") {
      const key = `/src/views/${menu.component}.vue`;
      component = modules[key];
    }

    const route: RouteRecordRaw = {
      path,
      name: menu.name || path.replace(/\//g, "_").replace(/^_/, ""),
      meta: {
        title: menu.title || menu.name,
        icon: menu.icon,
        keepAlive: menu.keepAlive === 1,
      },
    };

    if (component) {
      route.component = component;
    }

    if (menu.children?.length > 0) {
      const children = menu.children
        .map((c: any) => toRoute(c))
        .filter((r: any): r is RouteRecordRaw => r !== null);

      if (children.length > 0) {
        if (!component) {
          route.component = () => import("@/layouts/default/index.vue");
        }
        route.children = children;
      }
    }

    return route;
  }

  return menus
    .map((m) => toRoute(m))
    .filter((r): r is RouteRecordRaw => r !== null);
}

window.addEventListener("logout", () => {
  sessionStorage.removeItem("routesLoaded");
  window.location.reload();
});

router.afterEach(() => {
  NProgress.done();
});

export default router;
