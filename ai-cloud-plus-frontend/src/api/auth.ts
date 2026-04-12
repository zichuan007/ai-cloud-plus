import { request } from "@/utils/request";
import type {
  LoginRequest,
  LoginResponse,
  UserInfo,
  PermissionResponse,
  MenuTree,
} from "@/types";

/** 用户登录 */
export function login(data: LoginRequest) {
  return request.post<LoginResponse>("/api/auth/login", data);
}

/** 刷新令牌 */
export function refreshToken(refreshTokenStr: string) {
  return request.post<LoginResponse>("/api/auth/refresh", {
    refreshToken: refreshTokenStr,
  });
}

/** 用户登出 */
export function logout() {
  return request.post("/api/auth/logout");
}

/** 获取用户信息 */
export function getUserInfo() {
  return request.get<UserInfo>("/api/auth/info");
}

/** 获取用户权限 (后端缺失，使用菜单接口替代) */
export function getPermissions(): Promise<PermissionResponse> {
  // TODO: 待后端实现 GET /api/auth/permissions
  // 降级方案：从菜单接口获取权限树
  return request.get<MenuTree[]>("/api/menus/user-menus").then((menus) => ({
    menus,
    permissions: extractPermissions(menus),
    roles: [], // 角色信息从用户信息接口获取
  }));
}

/** 从菜单树提取权限标识 */
function extractPermissions(menus: MenuTree[]): string[] {
  const perms: string[] = [];
  function walk(items: MenuTree[]) {
    for (const item of items) {
      if (item.permission) perms.push(item.permission);
      if (item.children) walk(item.children);
    }
  }
  walk(menus);
  return perms;
}

/** 发送忘记密码验证码 */
export function sendForgotPasswordCode(data: {
  type: "email" | "phone";
  account: string;
}) {
  return request.post("/api/forgot-password/send-code", data);
}

/** 验证验证码 */
export function verifyForgotPasswordCode(email: string, code: string) {
  return request.post("/api/forgot-password/verify-code", null, {
    params: { email, code },
  });
}

/** 重置密码 */
export function resetPassword(data: {
  email: string;
  code: string;
  newPassword: string;
  confirmNewPassword: string;
}) {
  return request.post("/api/forgot-password/reset-password", data);
}
