package com.ai.cloud.wechat.oas.api;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import com.ai.cloud.wechat.oas.api.constant.WechatOaConstants;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;

import lombok.extern.slf4j.Slf4j;

/**
 * 微信公众号 API 调用封装
 *
 * @author libin
 * @version V2.0
 * @since 2026-04-15
 */
@Slf4j
@Component
public class WechatApiClient {

    @Value("${wechat.oa.app-id:}")
    private String appId;

    @Value("${wechat.oa.app-secret:}")
    private String appSecret;

    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * 获取 access_token (使用全局配置，仅用于测试)
     */
    @Deprecated
    public String getAccessToken() {

        return getAccessToken(appId, appSecret);
    }

    /**
     * 获取 access_token (支持多账号)
     */
    public String getAccessToken(String appId, String appSecret) {

        String url =
                String.format(
                        "https://api.weixin.qq.com/cgi-bin/token?grant_type=client_credential&appid=%s&secret=%s",
                        appId, appSecret);

        try {
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
            JSONObject json = JSON.parseObject(response.getBody());

            if (json.containsKey("access_token")) {
                return json.getString("access_token");
            } else {
                log.error(
                        "获取 access_token 失败: errcode={}, errmsg={}",
                        json.getInteger("errcode"),
                        json.getString("errmsg"));
                return null;
            }
        } catch (Exception e) {
            log.error("获取 access_token 异常", e);
            return null;
        }
    }

    /**
     * 获取用户详情
     */
    public JSONObject getUserInfo(String accessToken, String openId) {

        String url =
                String.format(
                        "https://api.weixin.qq.com/cgi-bin/user/info?access_token=%s&openid=%s&lang=zh_CN",
                        accessToken, openId);

        try {
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
            return JSON.parseObject(response.getBody());
        } catch (Exception e) {
            log.error("获取用户详情异常, openId={}", openId, e);
            return new JSONObject();
        }
    }

    /**
     * 批量获取用户详情
     */
    public JSONObject batchGetUserInfo(String accessToken, JSONArray userList) {

        String url =
                String.format(
                        "https://api.weixin.qq.com/cgi-bin/user/info/batchget?access_token=%s",
                        accessToken);

        try {
            JSONObject body = new JSONObject();
            body.put("user_list", userList);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> request = new HttpEntity<>(body.toJSONString(), headers);

            ResponseEntity<String> response =
                    restTemplate.postForEntity(url, request, String.class);
            return JSON.parseObject(response.getBody());
        } catch (Exception e) {
            log.error("批量获取用户详情异常", e);
            return new JSONObject();
        }
    }

    /**
     * 发布菜单
     */
    public boolean publishMenu(String accessToken, String menuJson) {

        String url =
                String.format(
                        "https://api.weixin.qq.com/cgi-bin/menu/create?access_token=%s",
                        accessToken);

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> request = new HttpEntity<>(menuJson, headers);

            ResponseEntity<String> response =
                    restTemplate.postForEntity(url, request, String.class);
            JSONObject json = JSON.parseObject(response.getBody());

            if (WechatOaConstants.SUCCESS_CODE == json.getInteger("errcode")) {
                log.info("发布菜单成功");
                return true;
            } else {
                log.error(
                        "发布菜单失败: errcode={}, errmsg={}",
                        json.getInteger("errcode"),
                        json.getString("errmsg"));
                return false;
            }
        } catch (Exception e) {
            log.error("发布菜单异常", e);
            return false;
        }
    }

    /**
     * 上传素材
     */
    public JSONObject uploadMaterial(String accessToken, String type, String filePath) {

        String url =
                String.format(
                        "https://api.weixin.qq.com/cgi-bin/material/add_material?access_token=%s&type=%s",
                        accessToken, type);

        try {
            // 使用 Multipart 上传
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);

            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("media", new FileSystemResource(filePath));

            HttpEntity<MultiValueMap<String, Object>> requestEntity =
                    new HttpEntity<>(body, headers);

            ResponseEntity<String> response =
                    restTemplate.postForEntity(url, requestEntity, String.class);
            return JSON.parseObject(response.getBody());
        } catch (Exception e) {
            log.error("上传素材异常", e);
            return new JSONObject();
        }
    }

    /**
     * 获取粉丝列表
     */
    public JSONObject getFans(String accessToken, String nextOpenId) {

        String url =
                String.format(
                        "https://api.weixin.qq.com/cgi-bin/user/get?access_token=%s&next_openid=%s",
                        accessToken, nextOpenId != null ? nextOpenId : "");

        try {
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
            return JSON.parseObject(response.getBody());
        } catch (Exception e) {
            log.error("获取粉丝列表异常", e);
            return new JSONObject();
        }
    }

    /**
     * 获取标签列表
     */
    public JSONObject getTags(String accessToken) {

        String url =
                String.format(
                        "https://api.weixin.qq.com/cgi-bin/tags/get?access_token=%s", accessToken);

        try {
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
            return JSON.parseObject(response.getBody());
        } catch (Exception e) {
            log.error("获取标签列表异常", e);
            return new JSONObject();
        }
    }

    /**
     * 发布图文消息
     */
    public boolean publishArticle(String accessToken, String articlesJson) {

        String url =
                String.format(
                        "https://api.weixin.qq.com/cgi-bin/message/mass/sendall?access_token=%s",
                        accessToken);

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> request = new HttpEntity<>(articlesJson, headers);

            ResponseEntity<String> response =
                    restTemplate.postForEntity(url, request, String.class);
            JSONObject json = JSON.parseObject(response.getBody());

            if (WechatOaConstants.SUCCESS_CODE == json.getInteger("errcode")) {
                log.info("发布图文成功");
                return true;
            } else {
                log.error(
                        "发布图文失败: errcode={}, errmsg={}",
                        json.getInteger("errcode"),
                        json.getString("errmsg"));
                return false;
            }
        } catch (Exception e) {
            log.error("发布图文异常", e);
            return false;
        }
    }

}
