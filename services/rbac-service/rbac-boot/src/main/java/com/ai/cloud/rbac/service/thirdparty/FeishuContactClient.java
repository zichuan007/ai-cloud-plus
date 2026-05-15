package com.ai.cloud.rbac.service.thirdparty;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;

import lombok.extern.slf4j.Slf4j;

/**
 * 飞书通讯录客户端 用于通过手机号查询飞书 Open ID，配置来源：本地 yml / Nacos
 *
 * @author libin
 * @version V5.0
 * @since 2026-04-20
 */
@Component
@Slf4j
public class FeishuContactClient {

    private final WebClient.Builder webClientBuilder;

    @Value("${thirdparty.feishu.app-id:}")
    private String appId;

    @Value("${thirdparty.feishu.app-secret:}")
    private String appSecret;

    public FeishuContactClient(WebClient.Builder webClientBuilder) {
        this.webClientBuilder = webClientBuilder;
    }

    private static final String FEISHU_API_BASE = "https://open.feishu.cn/open-apis";
    private volatile String cachedToken;
    private volatile long tokenExpireTime;

    /**
     * 根据手机号获取飞书 Open ID。
     *
     * @param mobile 手机号
     * @return Open ID，如果未找到返回 null
     */
    public String getOpenIdByMobile(String mobile) {
        if (mobile == null || mobile.isEmpty()) {
            return null;
        }

        String token = getTenantAccessToken();
        if (token == null) {
            log.error("获取飞书 Tenant Access Token 失败");
            return null;
        }

        try {
            Map<String, String> body = new HashMap<>();
            body.put("mobile", mobile);

            String response =
                    webClientBuilder
                            .build()
                            .post()
                            .uri(FEISHU_API_BASE + "/contact/v3/users/find_by_mobile")
                            .header("Authorization", "Bearer " + token)
                            .contentType(MediaType.APPLICATION_JSON)
                            .bodyValue(body)
                            .retrieve()
                            .bodyToMono(String.class)
                            .block();

            if (response == null) return null;

            JSONObject json = JSON.parseObject(response);
            int code = json.getIntValue("code");

            if (code == 0) {
                JSONObject data = json.getJSONObject("data");
                if (data != null) {
                    return data.getString("user_id");
                }
            } else {
                log.warn("飞书查询手机号失败: code={}, msg={}", code, json.getString("msg"));
            }
        } catch (Exception e) {
            log.error("飞书查询手机号异常: mobile={}", mobile, e);
        }

        return null;
    }

    /** 获取飞书 Tenant Access Token，带本地缓存。 */
    private String getTenantAccessToken() {
        long now = System.currentTimeMillis();
        if (cachedToken != null && now < tokenExpireTime) {
            return cachedToken;
        }

        if (appId.isEmpty() || appSecret.isEmpty()) {
            log.error("飞书配置缺失，请检查 thirdparty.feishu.app-id / app-secret");
            return null;
        }

        try {
            Map<String, String> body = new HashMap<>();
            body.put("app_id", appId);
            body.put("app_secret", appSecret);

            String response =
                    webClientBuilder
                            .build()
                            .post()
                            .uri(FEISHU_API_BASE + "/auth/v3/tenant_access_token/internal")
                            .contentType(MediaType.APPLICATION_JSON)
                            .bodyValue(body)
                            .retrieve()
                            .bodyToMono(String.class)
                            .block();

            if (response != null) {
                JSONObject json = JSON.parseObject(response);
                if (json.getIntValue("code") == 0) {
                    cachedToken = json.getString("tenant_access_token");
                    long expire = json.getLongValue("expire");
                    tokenExpireTime = now + (expire - 300) * 1000;
                    return cachedToken;
                } else {
                    log.error(
                            "获取飞书 Token 失败: code={}, msg={}",
                            json.getIntValue("code"),
                            json.getString("msg"));
                }
            }
        } catch (Exception e) {
            log.error("获取飞书 Token 异常", e);
        }

        return null;
    }
}
