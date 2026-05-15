package com.ai.cloud.wechat.oas.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import lombok.extern.slf4j.Slf4j;

/**
 * 微信消息XML解析与签名工具类
 *
 * @author libin
 * @version V1.0
 * @since 2026-05-14
 */
@Slf4j
public final class WechatXmlParser {

    private WechatXmlParser() {}

    /** 解析微信消息XML */
    public static Map<String, String> parseXml(String xml) {
        Map<String, String> map = new HashMap<>();
        try {
            String[] tags = {
                "MsgType", "Event", "FromUserName", "ToUserName", "Content", "EventKey"
            };
            for (String tag : tags) {
                String startTag = "<" + tag + ">";
                String endTag = "</" + tag + ">";
                int startIndex = xml.indexOf(startTag);
                int endIndex = xml.indexOf(endTag);
                if (startIndex != -1 && endIndex != -1) {
                    String value = xml.substring(startIndex + startTag.length(), endIndex);
                    if (value.startsWith("<![CDATA[") && value.endsWith("]]>")) {
                        value = value.substring(9, value.length() - 3);
                    }
                    map.put(tag, value);
                }
            }
        } catch (Exception e) {
            log.error("解析 XML 消息失败", e);
        }
        return map;
    }

    /** 验证微信签名 */
    public static boolean checkSignature(
            String callbackToken, String signature, String timestamp, String nonce) {
        if (callbackToken == null || callbackToken.isEmpty()) {
            log.error("未配置回调 Token，拒绝签名验证");
            return false;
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

    /** 构建文本回复XML */
    public static String buildTextReplyXml(String toUser, String fromUser, String content) {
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

    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
