package com.ai.cloud.rbac.service.thirdparty;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;

import com.ai.cloud.rbac.client.WorkflowServiceClient;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 钉钉通讯录客户端。 用于通过手机号查询钉钉 User ID。 配置来源：通过 Feign 调用 workflow-service 内部接口获取
 *
 * @author libin
 * @version V4.0
 * @since 2026-04-20
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class DingtalkContactClient {

    private final WebClient.Builder webClientBuilder;
    private final WorkflowServiceClient workflowServiceClient;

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

    /** 从 workflow-service 获取配置并请求 Token。 */
    private String getAccessToken() {
        long now = System.currentTimeMillis();
        if (cachedToken != null && now < tokenExpireTime) {
            return cachedToken;
        }

        try {
            // 1. 通过 Feign 远程获取配置
            String configJson = fetchChannelConfigFromWorkflow("dingtalk");
            if (configJson == null) {
                log.error("从流程引擎获取钉钉配置失败");
                return null;
            }

            JSONObject config = JSON.parseObject(configJson);
            String appKey = config.getString("app_key");
            String appSecret = config.getString("app_secret");

            if (appKey == null || appSecret == null) {
                log.error("钉钉配置中缺少 app_key 或 app_secret");
                return null;
            }

            // 2. 请求 Token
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
                }
            }
        } catch (Exception e) {
            log.error("获取钉钉 Token 异常", e);
        }

        return null;
    }

    /** 调用 workflow-service 获取渠道配置 JSON。 */
    private String fetchChannelConfigFromWorkflow(String channelCode) {
        try {
            // 使用 Feign 调用，自动负载均衡
            var result = workflowServiceClient.getChannelConfigs();

            if (result != null && result.isSuccess() && result.getData() != null) {
                Object channelDataObj = result.getData().get(channelCode);
                if (channelDataObj != null) {
                    JSONObject channelData = (JSONObject) JSON.toJSON(channelDataObj);
                    channelData.remove("enabled");
                    return channelData.toJSONString();
                }
            }
        } catch (Exception e) {
            log.error("调用流程引擎获取渠道配置失败: {}", channelCode, e);
        }
        return null;
    }
}
