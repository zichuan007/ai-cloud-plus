package com.ai.cloud.common.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * 网关签名验证工具类 用于验证下游服务接收到的请求是否来自网关，防止伪造 Header 攻击
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-12
 */
public class GatewaySignatureUtil {

    private static final String HMAC_SHA256 = "HmacSHA256";

    /**
     * 生成网关签名
     *
     * @param userId 用户ID
     * @param username 用户名
     * @param timestamp 时间戳
     * @param secret 签名密钥
     * @return 签名值（十六进制字符串）
     */
    public static String generateSignature(
            String userId, String username, long timestamp, String secret) {
        try {
            String data = userId + ":" + username + ":" + timestamp;
            Mac mac = Mac.getInstance(HMAC_SHA256);
            SecretKeySpec keySpec =
                    new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), HMAC_SHA256);
            mac.init(keySpec);
            byte[] hash = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(hash);
        } catch (Exception e) {
            throw new RuntimeException("生成签名失败", e);
        }
    }

    /**
     * 验证网关签名
     *
     * @param userId 用户ID
     * @param username 用户名
     * @param timestamp 时间戳
     * @param signature 签名值
     * @param secret 签名密钥
     * @param maxAgeMs 最大允许的时间差（毫秒），防止重放攻击
     * @return 签名是否有效
     */
    public static boolean verifySignature(
            String userId,
            String username,
            long timestamp,
            String signature,
            String secret,
            long maxAgeMs) {
        try {
            long currentTime = System.currentTimeMillis();
            if (Math.abs(currentTime - timestamp) > maxAgeMs) {
                return false;
            }
            String expectedSignature = generateSignature(userId, username, timestamp, secret);
            return MessageDigest.isEqual(
                    signature.getBytes(StandardCharsets.UTF_8),
                    expectedSignature.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            return false;
        }
    }

    /** 将字节数组转换为十六进制字符串 */
    private static String bytesToHex(byte[] bytes) {
        StringBuilder result = new StringBuilder();
        for (byte b : bytes) {
            result.append(String.format("%02x", b));
        }
        return result.toString();
    }
}
