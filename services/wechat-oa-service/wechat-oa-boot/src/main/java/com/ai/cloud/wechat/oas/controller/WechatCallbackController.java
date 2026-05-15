package com.ai.cloud.wechat.oas.controller;

import java.nio.charset.StandardCharsets;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ai.cloud.wechat.oas.service.IWechatMessageService;
import com.ai.cloud.wechat.oas.util.WechatXmlParser;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 微信公众号消息回调控制器 处理微信服务器推送的消息和事件
 *
 * @author libin
 * @version V2.0
 * @since 2026-04-18
 */
@Slf4j
@RestController
@RequestMapping("/wechat-oa/callback")
@RequiredArgsConstructor
public class WechatCallbackController {

    @Value("${wechat.oa.callback-token:}")
    private String callbackToken;

    private final IWechatMessageService wechatMessageService;

    /**
     * 验证回调 URL (微信服务器配置验证)
     *
     * @param signature 微信加密签名
     * @param timestamp 时间戳
     * @param nonce 随机数
     * @param echostr 随机字符串
     * @return 验证结果
     */
    @GetMapping(produces = "text/plain;charset=UTF-8")
    public String verifyUrl(
            @RequestParam("signature") String signature,
            @RequestParam("timestamp") String timestamp,
            @RequestParam("nonce") String nonce,
            @RequestParam("echostr") String echostr) {

        log.info(
                "收到微信 URL 验证请求, signature={}, timestamp={}, nonce={}", signature, timestamp, nonce);

        if (WechatXmlParser.checkSignature(callbackToken, signature, timestamp, nonce)) {
            log.info("微信 URL 验证成功");
            return echostr;
        }

        log.warn("微信 URL 验证失败");
        return "验证失败";
    }

    /**
     * 接收微信服务器推送的消息和事件
     *
     * @param signature 微信加密签名
     * @param timestamp 时间戳
     * @param nonce 随机数
     * @param request HTTP 请求
     * @return 回复消息 XML
     */
    @PostMapping(produces = "application/xml;charset=UTF-8")
    public String receiveMessage(
            @RequestParam("signature") String signature,
            @RequestParam("timestamp") String timestamp,
            @RequestParam("nonce") String nonce,
            HttpServletRequest request) {

        if (!WechatXmlParser.checkSignature(callbackToken, signature, timestamp, nonce)) {
            log.warn("消息签名验证失败");
            return "success";
        }

        try {
            String requestBody =
                    new String(request.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            log.info("收到微信推送消息: {}", requestBody);

            Map<String, String> messageMap = WechatXmlParser.parseXml(requestBody);
            String responseXml = wechatMessageService.processMessage(messageMap);

            log.info("回复微信消息: {}", responseXml);
            return responseXml != null ? responseXml : "success";
        } catch (Exception e) {
            log.error("处理微信消息异常", e);
            return "success";
        }
    }
}
