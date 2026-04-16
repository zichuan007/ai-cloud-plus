import { defineStore } from "pinia";
import { ref, computed } from "vue";
import Cookies from "js-cookie";
import router from "@/router";
import type { UserInfo } from "@/types";
import { getUserInfo, logout as logoutApi } from "@/api/auth";

export const useUserStore = defineStore("user", () => {
  const token = ref(Cookies.get("access_token") || "");
  const userInfo = ref<UserInfo | null>(null);
  const permissions = ref<string[]>([]);
  const roles = ref<string[]>([]);

  const isLoggedIn = computed(() => !!token.value);
  const nickname = computed(() => userInfo.value?.nickname || "");
  const avatar = computed(() => userInfo.value?.avatar || "");

  async function login(accessToken: string, refreshToken: string) {
    token.value = accessToken;
    Cookies.set("access_token", accessToken, { expires: 1 });
    Cookies.set("refresh_token", refreshToken, { expires: 7 });
  }

  async function fetchUserInfo() {
    const user = await getUserInfo();
    userInfo.value = user as UserInfo;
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
    token.value = "";
    userInfo.value = null;
    Cookies.remove("access_token");
    Cookies.remove("refresh_token");
    sessionStorage.removeItem("routesLoaded");
    window.dispatchEvent(new CustomEvent("logout"));
    router.push("/login");
  }

  return {
    token,
    userInfo,
    permissions,
    roles,
    isLoggedIn,
    nickname,
    avatar,
    login,
    fetchUserInfo,
    logout,
    resetState,
  };
});
