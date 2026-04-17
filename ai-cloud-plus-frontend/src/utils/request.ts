import axios, {
  type AxiosInstance,
  type AxiosRequestConfig,
  type AxiosResponse,
} from "axios";
import { ElMessage } from "element-plus";
import Cookies from "js-cookie";
import router from "@/router";

class RequestClient {
  private instance: AxiosInstance;

  constructor(config: AxiosRequestConfig) {
    this.instance = axios.create({
      baseURL: import.meta.env.VITE_API_BASE_URL || "/api",
      timeout: 15000,
      ...config,
    });

    this.setupInterceptors();
  }

  private setupInterceptors() {
    // 请求拦截器
    this.instance.interceptors.request.use(
      (config) => {
        if (config.url && !config.url.startsWith("/api")) {
          config.url = `/api${config.url}`;
        }

        const token = Cookies.get("access_token");
        if (token) {
          config.headers.Authorization = `Bearer ${token}`;
        }
        console.log(`[请求拦截] ${config.method?.toUpperCase()} ${config.url}`);
        return config;
      },
      (error) => Promise.reject(error),
    );

    // 响应拦截器
    this.instance.interceptors.response.use(
      (response: AxiosResponse) => {
        const { code, message, data, page } = response.data;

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
          if (page && typeof page === "object") {
            return { records: actualData, ...page };
          }
          return actualData;
        }

        if (code === 401) {
          this.handleUnauthorized(message);
          return Promise.reject(new Error(message));
        }

        ElMessage.error(message || "请求失败");
        return Promise.reject(new Error(message));
      },
      (error) => {
        console.error("[响应拦截] 错误:", error);
        if (error.response?.status === 401) {
          this.handleUnauthorized("认证令牌无效或已过期");
        } else if (error.response?.status === 403) {
          ElMessage.error("没有权限执行此操作");
        } else if (error.response?.status === 404) {
          ElMessage.error("请求的资源不存在");
        } else if (error.response?.status === 500) {
          ElMessage.error("服务器内部错误");
        } else {
          ElMessage.error(error.message || "网络错误");
        }
        return Promise.reject(error);
      },
    );
  }

  private handleUnauthorized(msg: string) {
    if (window.location.pathname === "/login") return;

    console.error("[认证失效]", msg);
    ElMessage.error({
      message: `登录已过期: ${msg}`,
      duration: 3000,
      showClose: true,
    });

    Cookies.remove("access_token");
    Cookies.remove("refresh_token");
    sessionStorage.removeItem("routesLoaded");

    // 延迟跳转让用户看到提示
    setTimeout(() => {
      router.push("/login");
    }, 1000);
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
