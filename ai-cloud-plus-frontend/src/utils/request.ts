import axios, {
  type AxiosInstance,
  type AxiosRequestConfig,
  type AxiosResponse,
  type InternalAxiosRequestConfig,
} from "axios";
import { ElMessage } from "element-plus";
import type { ApiResponse } from "@/types";
import Cookies from "js-cookie";
import { useUserStore } from "@/stores/user";
import router from "@/router";

// 用于存储未完成的请求
const pendingRequests = new Map<string, AbortController>();

class RequestClient {
  private instance: AxiosInstance;
  private isHandling401 = false;

  constructor(config: AxiosRequestConfig) {
    this.instance = axios.create({
      baseURL: import.meta.env.VITE_API_BASE_URL || "/api",
      timeout: 15000,
      ...config,
    });

    this.setupInterceptors();
  }

  // 生成请求唯一 Key
  private getRequestKey(config: InternalAxiosRequestConfig): string {
    const { method, url, params, data } = config;
    return [method, url, JSON.stringify(params), JSON.stringify(data)].join(
      "&",
    );
  }

  // 取消重复请求
  private cancelPendingRequest(config: InternalAxiosRequestConfig): void {
    const key = this.getRequestKey(config);
    if (pendingRequests.has(key)) {
      pendingRequests.get(key)?.abort();
      pendingRequests.delete(key);
    }
  }

  // 取消所有未完成的请求 (用于路由切换或登出)
  cancelAllRequests(): void {
    pendingRequests.forEach((controller) => controller.abort());
    pendingRequests.clear();
  }

  private setupInterceptors() {
    // 请求拦截器
    this.instance.interceptors.request.use(
      (config) => {
        // 1. 取消重复请求 (防抖/竞态处理)
        this.cancelPendingRequest(config);

        // 2. 创建新的 AbortController
        const controller = new AbortController();
        config.signal = controller.signal;

        // 3. 存储当前请求
        const key = this.getRequestKey(config);
        pendingRequests.set(key, controller);

        // 优先从 Cookie 读取 token
        const token = Cookies.get("access_token");
        if (token) {
          config.headers.Authorization = `Bearer ${token}`;
        }

        // 添加 TraceId
        config.headers["X-Trace-Id"] = this.generateTraceId();

        return config;
      },
      (error) => {
        return Promise.reject(error);
      },
    );

    // 响应拦截器
    this.instance.interceptors.response.use(
      (response: AxiosResponse<ApiResponse>) => {
        // 请求完成后从 pending 列表中移除
        const key = this.getRequestKey(
          response.config as InternalAxiosRequestConfig,
        );
        pendingRequests.delete(key);

        const { code, message, data } = response.data;

        // 处理双层嵌套响应
        let actualData = data;
        if (
          data &&
          typeof data === "object" &&
          "data" in data &&
          (data as any).code !== undefined
        ) {
          actualData = (data as any).data;
        }

        if (code === 200 || code === 0) {
          // 兼容分页结构
          if ((response.data as any).page && Array.isArray(actualData)) {
            return {
              records: actualData,
              total: (response.data as any).page.total,
              current: (response.data as any).page.current,
              size: (response.data as any).page.size,
              pages: (response.data as any).page.pages,
            } as any;
          }
          if (actualData && "records" in actualData && "total" in actualData) {
            return actualData as any;
          }
          return actualData as any;
        }

        // 业务错误处理
        if (code === 401) {
          this.handleUnauthorized();
          return Promise.reject(new Error(message));
        }

        if (code === 403) {
          ElMessage.error("您没有权限执行此操作");
          return Promise.reject(new Error(message));
        }

        ElMessage.error(message || "请求失败");
        return Promise.reject(new Error(message));
      },
      (error) => {
        // 忽略被取消的请求 (不报错)
        if (axios.isCancel(error)) {
          return Promise.reject(error);
        }

        // HTTP 错误处理
        if (error.response) {
          const { status, data } = error.response;
          switch (status) {
            case 401:
              this.handleUnauthorized();
              break;
            case 403:
              ElMessage.error("您没有权限执行此操作");
              break;
            case 404:
              ElMessage.error("请求的资源不存在");
              break;
            case 500:
              ElMessage.error("服务器内部错误");
              break;
            default:
              ElMessage.error(data?.message || `请求失败 (${status})`);
          }
        } else if (error.request) {
          // 只有非取消错误才提示网络错误
          if (!axios.isCancel(error)) {
            ElMessage.error("网络连接失败，请检查网络设置");
          }
        } else {
          ElMessage.error("请求配置错误");
        }

        return Promise.reject(error);
      },
    );
  }

  private async handleUnauthorized() {
    if (this.isHandling401) return;
    this.isHandling401 = true;

    const refreshToken = Cookies.get("refresh_token");
    if (!refreshToken) {
      // 没有 Refresh Token，直接登出
      this.forceLogout();
      return;
    }

    try {
      // 尝试刷新 Token
      const response = await this.instance.post("/auth/refresh", {
        refreshToken: refreshToken,
      });

      if (response.data.code === 200 || response.data.code === 0) {
        const { accessToken, refreshToken: newRefreshToken } =
          response.data.data;

        // 更新 Cookie
        Cookies.set("access_token", accessToken, { expires: 1 });
        if (newRefreshToken) {
          Cookies.set("refresh_token", newRefreshToken, { expires: 7 });
        }

        // 重试原请求 (这里简化处理，实际可维护请求队列)
        // 由于 Axios 拦截器机制，刷新成功后会自动继续后续请求
        this.isHandling401 = false;
      } else {
        this.forceLogout();
      }
    } catch (error) {
      // 刷新失败，强制登出
      this.forceLogout();
    }
  }

  private forceLogout() {
    Cookies.remove("access_token");
    Cookies.remove("refresh_token");

    const userStore = useUserStore();
    userStore.resetState();

    this.cancelAllRequests();
    router.push(`/login?redirect=${router.currentRoute.value.fullPath}`);

    setTimeout(() => {
      this.isHandling401 = false;
    }, 1000);
  }

  private generateTraceId(): string {
    return `trace-${Date.now()}-${Math.random().toString(36).substring(2, 10)}`;
  }

  get<T = any>(url: string, config?: AxiosRequestConfig): Promise<T> {
    return this.instance.get(url, config);
  }

  post<T = any>(
    url: string,
    data?: any,
    config?: AxiosRequestConfig,
  ): Promise<T> {
    return this.instance.post(url, data, config);
  }

  put<T = any>(
    url: string,
    data?: any,
    config?: AxiosRequestConfig,
  ): Promise<T> {
    return this.instance.put(url, data, config);
  }

  delete<T = any>(url: string, config?: AxiosRequestConfig): Promise<T> {
    return this.instance.delete(url, config);
  }
}

export const request = new RequestClient({});
export default request;
