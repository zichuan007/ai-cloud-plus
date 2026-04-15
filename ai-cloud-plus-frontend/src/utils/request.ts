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
        // 统一添加 /api 前缀，避免在每个接口文件中重复书写
        if (config.url && !config.url.startsWith("/api")) {
          config.url = `/api${config.url}`;
        }

        const token = Cookies.get("access_token");
        if (token) {
          config.headers.Authorization = `Bearer ${token}`;
        }
        return config;
      },
      (error) => Promise.reject(error),
    );

    // 响应拦截器
    this.instance.interceptors.response.use(
      (response: AxiosResponse) => {
        const { code, message, data, page } = response.data;

        // 处理双层嵌套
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
          // 如果有 page 信息，说明是分页接口，返回 { data, page }
          if (page && typeof page === "object") {
            return { records: actualData, ...page };
          }
          return actualData;
        }

        if (code === 401) {
          this.handleUnauthorized();
          return Promise.reject(new Error(message));
        }

        ElMessage.error(message || "请求失败");
        return Promise.reject(new Error(message));
      },
      (error) => {
        if (error.response?.status === 401) {
          this.handleUnauthorized();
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

  private handleUnauthorized() {
    Cookies.remove("access_token");
    Cookies.remove("refresh_token");
    sessionStorage.removeItem("routesLoaded");
    router.push("/login");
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
