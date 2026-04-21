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
 * 飞书通讯录客户端。 用于通过手机号查询飞书 Open ID。 配置来源：通过 Feign 调用 workflow-service 内部接口获取
 *
 * @author libin
 * @version V4.0
 * @since 2026-04-20
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class FeishuContactClient {

    private final WebClient.Builder webClientBuilder;
    private final WorkflowServiceClient workflowServiceClient;

    private static final String FEISHU_API_BASE = "https://open.feishu.cn/open-apis";
    private volatile String cachedToken;
    private volatile long tokenExpireTime;

    /** 根据手机号获取飞书 Open ID。 */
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

    /** 从 workflow-service 获取配置并请求 Token。 */
    private String getTenantAccessToken() {
        long now = System.currentTimeMillis();
        if (cachedToken != null && now < tokenExpireTime) {
            return cachedToken;
        }

        try {
            // 1. 通过 Feign 远程获取配置
            String configJson = fetchChannelConfigFromWorkflow("feishu");
            if (configJson == null) {
                log.error("从流程引擎获取飞书配置失败");
                return null;
            }

            JSONObject config = JSON.parseObject(configJson);
            String appId = config.getString("app_id");
            String appSecret = config.getString("app_secret");

            if (appId == null || appSecret == null) {
                log.error("飞书配置中缺少 app_id 或 app_secret");
                return null;
            }

            // 2. 请求 Token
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
                }
            }
        } catch (Exception e) {
            log.error("获取飞书 Token 异常", e);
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
                    channelData.remove("enabled"); // 移除业务字段
                    return channelData.toJSONString();
                }
            }
        } catch (Exception e) {
            log.error("调用流程引擎获取渠道配置失败: {}", channelCode, e);
        }
        return null;
    }
}
