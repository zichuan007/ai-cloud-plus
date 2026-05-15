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
 * 钉钉通讯录客户端 用于通过手机号查询钉钉 User ID，配置来源：本地 yml / Nacos
 *
 * @author libin
 * @version V5.0
 * @since 2026-04-20
 */
@Component
@Slf4j
public class DingtalkContactClient {

    private final WebClient.Builder webClientBuilder;

    @Value("${thirdparty.dingtalk.app-key:}")
    private String appKey;

    @Value("${thirdparty.dingtalk.app-secret:}")
    private String appSecret;

    public DingtalkContactClient(WebClient.Builder webClientBuilder) {
        this.webClientBuilder = webClientBuilder;
    }

    private static final String DINGTALK_API_BASE = "https://oapi.dingtalk.com";
    private volatile String cachedToken;
    private volatile long tokenExpireTime;

    /**
     * 根据手机号获取钉钉 User ID。
     *
     * @param mobile 手机号
     * @return User ID，如果未找到返回 null
     */
    public String getUserIdByMobile(String mobile) {
        if (mobile == null || mobile.isEmpty()) {
            return null;
        }

        String token = getAccessToken();
        if (token == null) {
            log.error("获取钉钉 Access Token 失败");
            return null;
        }

        try {
            Map<String, String> body = new HashMap<>();
            body.put("mobile", mobile);

            String response =
                    webClientBuilder
                            .build()
                            .post()
                            .uri(
                                    DINGTALK_API_BASE
                                            + "/topapi/v2/user/getbymobile?access_token={token}",
                                    token)
                            .contentType(MediaType.APPLICATION_JSON)
                            .bodyValue(body)
                            .retrieve()
                            .bodyToMono(String.class)
                            .block();

            if (response == null) return null;

            JSONObject json = JSON.parseObject(response);
            int errcode = json.getIntValue("errcode");

            if (errcode == 0) {
                JSONObject result = json.getJSONObject("result");
                if (result != null) {
                    return result.getString("userid");
                }
            } else {
                log.warn("钉钉查询手机号失败: errcode={}, errmsg={}", errcode, json.getString("errmsg"));
            }
        } catch (Exception e) {
            log.error("钉钉查询手机号异常: mobile={}", mobile, e);
        }

        return null;
    }

    /** 获取钉钉 Access Token，带本地缓存。 */
    private String getAccessToken() {
        long now = System.currentTimeMillis();
        if (cachedToken != null && now < tokenExpireTime) {
            return cachedToken;
        }

        if (appKey.isEmpty() || appSecret.isEmpty()) {
            log.error("钉钉配置缺失，请检查 thirdparty.dingtalk.app-key / app-secret");
            return null;
        }

        try {
            String response =
                    webClientBuilder
                            .build()
                            .get()
                            .uri(
                                    DINGTALK_API_BASE
                                            + "/gettoken?appkey={appKey}&appsecret={appSecret}",
                                    appKey,
                                    appSecret)
                            .retrieve()
                            .bodyToMono(String.class)
                            .block();

            if (response != null) {
                JSONObject json = JSON.parseObject(response);
                if (json.getIntValue("errcode") == 0) {
                    cachedToken = json.getString("access_token");
                    long expiresIn = json.getLongValue("expires_in");
                    tokenExpireTime = now + (expiresIn - 300) * 1000;
                    return cachedToken;
                } else {
                    log.error(
                            "获取钉钉 Token 失败: errcode={}, errmsg={}",
                            json.getIntValue("errcode"),
                            json.getString("errmsg"));
                }
            }
        } catch (Exception e) {
            log.error("获取钉钉 Token 异常", e);
        }

        return null;
    }
}
