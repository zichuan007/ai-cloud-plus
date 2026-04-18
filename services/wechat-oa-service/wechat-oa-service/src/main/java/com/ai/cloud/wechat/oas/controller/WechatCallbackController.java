package com.ai.cloud.wechat.oas.controller;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.ai.cloud.wechat.oas.api.constant.WechatOaConstants;
import com.ai.cloud.wechat.oas.dao.entity.AutoReplyRule;
import com.ai.cloud.wechat.oas.dao.entity.FanUser;
import com.ai.cloud.wechat.oas.service.IAutoReplyRuleService;
import com.ai.cloud.wechat.oas.service.IFanUserService;
import com.ai.cloud.wechat.oas.service.IWechatAccountService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 微信公众号消息回调控制器
 * 处理微信服务器推送的消息和事件
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-18
 */
@Slf4j
@RestController
@RequestMapping("/wechat-oa/callback")
@RequiredArgsConstructor
public class WechatCallbackController {

    @Value("${wechat.oa.callback-token:}")
    private String callbackToken;

    @Value("${wechat.oa.callback-aes-key:}")
    private String callbackAesKey;

    private final StringRedisTemplate stringRedisTemplate;
    private final IWechatAccountService wechatAccountService;
    private final IFanUserService fanUserService;
    private final IAutoReplyRuleService autoReplyRuleService;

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

        log.info("收到微信 URL 验证请求, signature={}, timestamp={}, nonce={}", signature, timestamp, nonce);

        if (checkSignature(signature, timestamp, nonce)) {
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

        if (!checkSignature(signature, timestamp, nonce)) {
            log.warn("消息签名验证失败");
            return "success";
        }

        try {
            // 读取请求体
            String requestBody = new String(request.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            log.info("收到微信推送消息: {}", requestBody);

            // 解析 XML 消息
            Map<String, String> messageMap = parseXml(requestBody);
            String msgType = messageMap.get("MsgType");
            String event = messageMap.get("Event");
            String fromUser = messageMap.get("FromUserName");
            String toUser = messageMap.get("ToUserName");

            // 根据消息类型和事件类型处理
            String responseXml = handleMessage(msgType, event, messageMap);

            log.info("回复微信消息: {}", responseXml);
            return responseXml != null ? responseXml : "success";
        } catch (Exception e) {
            log.error("处理微信消息异常", e);
            return "success";
        }
    }

    /**
     * 处理微信消息
     */
    private String handleMessage(String msgType, String event, Map<String, String> messageMap) {
        String fromUser = messageMap.get("FromUserName");
        String toUser = messageMap.get("ToUserName");

        // 事件处理
        if ("event".equalsIgnoreCase(msgType)) {
            return handleEvent(event, messageMap);
        }

        // 文本消息处理
        if ("text".equalsIgnoreCase(msgType)) {
            return handleTextMessage(messageMap);
        }

        // 其他消息类型暂不处理
        log.info("未处理的消息类型: msgType={}", msgType);
        return "success";
    }

    /**
     * 处理事件
     */
    private String handleEvent(String event, Map<String, String> messageMap) {
        String fromUser = messageMap.get("FromUserName");
        String toUser = messageMap.get("ToUserName");

        switch (event != null ? event.toLowerCase() : "") {
            case "subscribe":
                return handleSubscribeEvent(messageMap);
            case "unsubscribe":
                return handleUnsubscribeEvent(messageMap);
            case "click":
                return handleClickEvent(messageMap);
            case "view":
                log.info("用户点击菜单跳转: fromUser={}, eventKey={}", fromUser, messageMap.get("EventKey"));
                break;
            default:
                log.info("未处理的事件类型: event={}", event);
        }

        return "success";
    }

    /**
     * 处理关注事件
     */
    private String handleSubscribeEvent(Map<String, String> messageMap) {
        String fromUser = messageMap.get("FromUserName");
        log.info("用户关注公众号: openId={}", fromUser);

        // 更新粉丝关注状态
        updateFanSubscribeStatus(fromUser, true);

        // 发送关注回复
        return getAutoReplyByRuleType(WechatOaConstants.ReplyRuleType.FOLLOW, messageMap);
    }

    /**
     * 处理取消关注事件
     */
    private String handleUnsubscribeEvent(Map<String, String> messageMap) {
        String fromUser = messageMap.get("FromUserName");
        log.info("用户取消关注公众号: openId={}", fromUser);

        // 更新粉丝取消关注状态
        updateFanSubscribeStatus(fromUser, false);

        return "success";
    }

    /**
     * 处理菜单点击事件
     */
    private String handleClickEvent(Map<String, String> messageMap) {
        String eventKey = messageMap.get("EventKey");
        log.info("用户点击菜单: eventKey={}", eventKey);

        // 根据 eventKey 匹配自动回复规则
        return getAutoReplyByRuleType(WechatOaConstants.ReplyRuleType.KEYWORD, messageMap);
    }

    /**
     * 处理文本消息
     */
    private String handleTextMessage(Map<String, String> messageMap) {
        String content = messageMap.get("Content");
        log.info("收到文本消息: content={}", content);

        // 匹配关键词回复规则
        return getAutoReplyByRuleType(WechatOaConstants.ReplyRuleType.KEYWORD, messageMap);
    }

    /**
     * 根据规则类型获取自动回复
     */
    private String getAutoReplyByRuleType(int ruleType, Map<String, String> messageMap) {
        String fromUser = messageMap.get("FromUserName");
        String toUser = messageMap.get("ToUserName");
        String content = messageMap.get("Content");

        // 查询匹配的自动回复规则
        LambdaQueryWrapper<AutoReplyRule> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AutoReplyRule::getRuleType, ruleType)
                .eq(AutoReplyRule::getEnabled, 1)
                .orderByAsc(AutoReplyRule::getPriority);

        // 如果是关键词回复，需要匹配关键词
        if (ruleType == WechatOaConstants.ReplyRuleType.KEYWORD && content != null) {
            wrapper.like(AutoReplyRule::getKeywords, content);
        }

        AutoReplyRule rule = autoReplyRuleService.getOne(wrapper, false);
        if (rule != null) {
            return buildTextReplyXml(fromUser, toUser, rule.getReplyContent());
        }

        return "success";
    }

    /**
     * 更新粉丝关注状态
     */
    private void updateFanSubscribeStatus(String openId, boolean subscribed) {
        try {
            LambdaQueryWrapper<FanUser> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(FanUser::getOpenId, openId);
            FanUser fan = fanUserService.getOne(wrapper, false);

            if (fan != null) {
                fan.setSubscribeStatus(subscribed ? 1 : 0);
                if (subscribed) {
                    fan.setSubscribeTime(LocalDateTime.now());
                } else {
                    fan.setUnsubscribeTime(LocalDateTime.now());
                }
                fan.setUpdateTime(LocalDateTime.now());
                fanUserService.updateById(fan);
            }
        } catch (Exception e) {
            log.error("更新粉丝关注状态失败, openId={}", openId, e);
        }
    }

    /**
     * 构建文本回复 XML
     */
    private String buildTextReplyXml(String toUser, String fromUser, String content) {
        return String.format(
                "<xml>"
                        + "<ToUserName><![CDATA[%s]]></ToUserName>"
                        + "<FromUserName><![CDATA[%s]]></FromUserName>"
                        + "<CreateTime>%d</CreateTime>"
                        + "<MsgType><![CDATA[text]]></MsgType>"
                        + "<Content><![CDATA[%s]]></Content>"
                        + "</xml>",
                toUser, fromUser, System.currentTimeMillis() / 1000, content);
    }

    /**
     * 解析 XML 消息
     */
    private Map<String, String> parseXml(String xml) {
        // 简化的 XML 解析，实际项目中建议使用 WxJava SDK 或更完善的 XML 解析库
        Map<String, String> map = new java.util.HashMap<>();
        try {
            // 提取 XML 标签内容
            String[] tags = {"MsgType", "Event", "FromUserName", "ToUserName", "Content", "EventKey"};
            for (String tag : tags) {
                String startTag = "<" + tag + ">";
                String endTag = "</" + tag + ">";
                int startIndex = xml.indexOf(startTag);
                int endIndex = xml.indexOf(endTag);
                if (startIndex != -1 && endIndex != -1) {
                    String value = xml.substring(startIndex + startTag.length(), endIndex);
                    map.put(tag, value);
                }
            }
        } catch (Exception e) {
            log.error("解析 XML 消息失败", e);
        }
        return map;
    }

    /**
     * 验证签名
     */
    private boolean checkSignature(String signature, String timestamp, String nonce) {
        if (callbackToken == null || callbackToken.isEmpty()) {
            log.warn("未配置回调 Token，跳过签名验证");
            return true;
        }

        String[] arr = new String[] {callbackToken, timestamp, nonce};
        Arrays.sort(arr);

        StringBuilder content = new StringBuilder();
        for (String s : arr) {
            content.append(s);
        }

        try {
            MessageDigest md = MessageDigest.getInstance("SHA-1");
            byte[] digest = md.digest(content.toString().getBytes(StandardCharsets.UTF_8));
            String tmpStr = bytesToHex(digest);
            return tmpStr.equalsIgnoreCase(signature);
        } catch (Exception e) {
            log.error("签名验证异常", e);
            return false;
        }
    }

    /**
     * 字节数组转十六进制字符串
     */
    private String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
