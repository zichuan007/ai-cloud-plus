import { defineStore } from "pinia";
import { ref, computed } from "vue";
import Cookies from "js-cookie";
import type { UserInfo, MenuTree } from "@/types";
import { getUserInfo, getPermissions, logout as logoutApi } from "@/api/auth";
import router from "@/router";

export const useUserStore = defineStore("user", () => {
  // State
  const accessToken = ref<string>(Cookies.get("access_token") || "");
  const refreshToken = ref<string>(Cookies.get("refresh_token") || "");
  const userInfo = ref<UserInfo | null>(null);
  const permissions = ref<string[]>([]);
  const roles = ref<string[]>([]);
  const menus = ref<MenuTree[]>([]);

  // Getters
  const isLoggedIn = computed(() => !!accessToken.value);
  const nickname = computed(() => userInfo.value?.nickname || "");
  const avatar = computed(() => userInfo.value?.avatar || "");

  // Actions
  async function login(token: string, refresh: string) {
    accessToken.value = token;
    refreshToken.value = refresh;

    Cookies.set("access_token", token, { expires: 1 });
    Cookies.set("refresh_token", refresh, { expires: 7 });
  }

  async function fetchUserInfo() {
    try {
      // 先获取用户基本信息
      const user = await getUserInfo();

      // 再获取权限菜单
      let perm: { menus: MenuTree[]; permissions: string[]; roles: string[] };
      try {
        perm = await getPermissions();
      } catch (permError) {
        console.warn("获取权限菜单失败，使用默认值:", permError);
        perm = { menus: [], permissions: [], roles: [] };
      }

      // 安全地适配后端 UserDto 到前端 UserInfo
      userInfo.value = {
        id: user.id || 0,
        username: user.username || "",
        userNo: user.userNo || "",
        nickname: user.nickname || user.username || "",
        avatar: user.avatar || "",
        email: user.email || "",
        phone: user.phone || "",
        departmentId: user.departmentId || user.deptId || 0,
        departmentName: user.departmentName || "",
        roles: Array.isArray(user.roles)
          ? user.roles
          : typeof user.roleIds === "string"
            ? user.roleIds.split(",").filter(Boolean)
            : perm.roles || [],
        permissions: perm.permissions || [],
      } as UserInfo;

      permissions.value = perm.permissions || [];
      roles.value = userInfo.value.roles || [];
      menus.value = perm.menus || [];
    } catch (error) {
      console.error("获取用户信息失败:", error);
      throw error;
    }
  }

  async function logout() {
    try {
      await logoutApi();
    } catch {
      // 忽略登出接口错误
    } finally {
      resetState();
    }
  }

  function resetState() {
    accessToken.value = "";
    refreshToken.value = "";
    userInfo.value = null;
    permissions.value = [];
    roles.value = [];
    menus.value = [];

    Cookies.remove("access_token");
    Cookies.remove("refresh_token");

    // 触发登出事件，通知路由守卫重置标记
    window.dispatchEvent(new CustomEvent("logout"));

    router.push("/login");
  }

  function hasPermission(permission: string): boolean {
    return permissions.value.includes(permission);
  }

  function hasRole(role: string): boolean {
    return roles.value.includes(role);
  }

  return {
    accessToken,
    refreshToken,
    userInfo,
    permissions,
    roles,
    menus,
    isLoggedIn,
    nickname,
    avatar,
    login,
    fetchUserInfo,
    logout,
    resetState,
    hasPermission,
    hasRole,
  };
});
