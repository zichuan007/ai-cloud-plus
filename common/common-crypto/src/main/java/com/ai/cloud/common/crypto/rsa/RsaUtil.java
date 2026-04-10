package com.ai.cloud.common.crypto.rsa;

import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

import javax.crypto.Cipher;

/**
 * RSA 加解密工具类 支持 RSA-2048 加密/解密/签名/验签
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-10
 */
public final class RsaUtil {

    private static final String ALGORITHM = "RSA";
    private static final String SIGNATURE_ALGORITHM = "SHA256withRSA";
    private static final int KEY_SIZE = 2048;
    private static final int MAX_ENCRYPT_BLOCK = 245;
    private static final int MAX_DECRYPT_BLOCK = 256;

    private RsaUtil() {}

    /**
     * 生成 RSA 密钥对
     *
     * @return 密钥对 (公钥、私钥)
     */
    public static RsaKeyPair generateKeyPair() {
        try {
            KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance(ALGORITHM);
            keyPairGenerator.initialize(KEY_SIZE);
            KeyPair keyPair = keyPairGenerator.generateKeyPair();

            String publicKey = Base64.getEncoder().encodeToString(keyPair.getPublic().getEncoded());
            String privateKey =
                    Base64.getEncoder().encodeToString(keyPair.getPrivate().getEncoded());

            return new RsaKeyPair(publicKey, privateKey);
        } catch (Exception e) {
            throw new RuntimeException("生成 RSA 密钥对失败", e);
        }
    }

    /**
     * 公钥加密
     *
     * @param plainText 明文
     * @param base64PublicKey Base64 编码的公钥
     * @return Base64 编码的密文
     */
    public static String encryptByPublicKey(String plainText, String base64PublicKey) {
        try {
            byte[] keyBytes = Base64.getDecoder().decode(base64PublicKey);
            X509EncodedKeySpec keySpec = new X509EncodedKeySpec(keyBytes);
            KeyFactory keyFactory = KeyFactory.getInstance(ALGORITHM);
            PublicKey publicKey = keyFactory.generatePublic(keySpec);

            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, publicKey);

            byte[] data = plainText.getBytes(StandardCharsets.UTF_8);
            byte[] encrypted = doFinalWithBlocks(cipher, data, MAX_ENCRYPT_BLOCK);

            return Base64.getEncoder().encodeToString(encrypted);
        } catch (Exception e) {
            throw new RuntimeException("RSA 公钥加密失败", e);
        }
    }

    /**
     * 私钥解密
     *
     * @param base64CipherText Base64 编码的密文
     * @param base64PrivateKey Base64 编码的私钥
     * @return 明文
     */
    public static String decryptByPrivateKey(String base64CipherText, String base64PrivateKey) {
        try {
            byte[] keyBytes = Base64.getDecoder().decode(base64PrivateKey);
            PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(keyBytes);
            KeyFactory keyFactory = KeyFactory.getInstance(ALGORITHM);
            PrivateKey privateKey = keyFactory.generatePrivate(keySpec);

            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, privateKey);

            byte[] data = Base64.getDecoder().decode(base64CipherText);
            byte[] decrypted = doFinalWithBlocks(cipher, data, MAX_DECRYPT_BLOCK);

            return new String(decrypted, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new RuntimeException("RSA 私钥解密失败", e);
        }
    }

    /**
     * 私钥签名
     *
     * @param data 待签名数据
     * @param base64PrivateKey Base64 编码的私钥
     * @return Base64 编码的签名
     */
    public static String sign(String data, String base64PrivateKey) {
        try {
            byte[] keyBytes = Base64.getDecoder().decode(base64PrivateKey);
            PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(keyBytes);
            KeyFactory keyFactory = KeyFactory.getInstance(ALGORITHM);
            PrivateKey privateKey = keyFactory.generatePrivate(keySpec);

            Signature signature = Signature.getInstance(SIGNATURE_ALGORITHM);
            signature.initSign(privateKey);
            signature.update(data.getBytes(StandardCharsets.UTF_8));

            return Base64.getEncoder().encodeToString(signature.sign());
        } catch (Exception e) {
            throw new RuntimeException("RSA 签名失败", e);
        }
    }

    /**
     * 公钥验签
     *
     * @param data 原始数据
     * @param base64Sign Base64 编码的签名
     * @param base64PublicKey Base64 编码的公钥
     * @return 验签结果
     */
    public static boolean verify(String data, String base64Sign, String base64PublicKey) {
        try {
            byte[] keyBytes = Base64.getDecoder().decode(base64PublicKey);
            X509EncodedKeySpec keySpec = new X509EncodedKeySpec(keyBytes);
            KeyFactory keyFactory = KeyFactory.getInstance(ALGORITHM);
            PublicKey publicKey = keyFactory.generatePublic(keySpec);

            Signature signature = Signature.getInstance(SIGNATURE_ALGORITHM);
            signature.initVerify(publicKey);
            signature.update(data.getBytes(StandardCharsets.UTF_8));

            return signature.verify(Base64.getDecoder().decode(base64Sign));
        } catch (Exception e) {
            throw new RuntimeException("RSA 验签失败", e);
        }
    }

    private static byte[] doFinalWithBlocks(Cipher cipher, byte[] data, int maxBlockSize)
            throws Exception {
        int inputLen = data.length;
        int offSet = 0;
        byte[] resultBytes = new byte[0];

        while (inputLen - offSet > 0) {
            byte[] block;
            if (inputLen - offSet > maxBlockSize) {
                block = cipher.doFinal(data, offSet, maxBlockSize);
            } else {
                block = cipher.doFinal(data, offSet, inputLen - offSet);
            }
            byte[] tempResult = new byte[resultBytes.length + block.length];
            System.arraycopy(resultBytes, 0, tempResult, 0, resultBytes.length);
            System.arraycopy(block, 0, tempResult, resultBytes.length, block.length);
            resultBytes = tempResult;
            offSet += maxBlockSize;
        }

        return resultBytes;
    }

    public static class RsaKeyPair {
        private final String publicKey;
        private final String privateKey;

        public RsaKeyPair(String publicKey, String privateKey) {
            this.publicKey = publicKey;
            this.privateKey = privateKey;
        }

        public String getPublicKey() {
            return publicKey;
        }

        public String getPrivateKey() {
            return privateKey;
        }
    }
}
