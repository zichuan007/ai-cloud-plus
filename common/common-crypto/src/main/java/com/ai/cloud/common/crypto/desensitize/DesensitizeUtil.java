package com.ai.cloud.common.crypto.desensitize;

import java.util.regex.Pattern;

/**
 * 数据脱敏工具类 支持手机号、身份证、银行卡、姓名、邮箱等敏感数据脱敏
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-10
 */
public final class DesensitizeUtil {

    private DesensitizeUtil() {}

    /**
     * 手机号脱敏 保留前 3 后 4 位
     *
     * @param phone 手机号
     * @return 脱敏后的手机号
     */
    public static String phone(String phone) {
        if (phone == null || phone.length() < 7) {
            return phone;
        }
        return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
    }

    /**
     * 身份证号脱敏 保留前 6 后 4 位
     *
     * @param idCard 身份证号
     * @return 脱敏后的身份证号
     */
    public static String idCard(String idCard) {
        if (idCard == null || idCard.length() < 10) {
            return idCard;
        }
        return idCard.substring(0, 6) + "********" + idCard.substring(idCard.length() - 4);
    }

    /**
     * 银行卡号脱敏 保留前 4 后 4 位
     *
     * @param bankCard 银行卡号
     * @return 脱敏后的银行卡号
     */
    public static String bankCard(String bankCard) {
        if (bankCard == null || bankCard.length() < 8) {
            return bankCard;
        }
        return bankCard.substring(0, 4) + " **** **** " + bankCard.substring(bankCard.length() - 4);
    }

    /**
     * 姓名脱敏 保留姓，其余用 * 替代
     *
     * @param name 姓名
     * @return 脱敏后的姓名
     */
    public static String name(String name) {
        if (name == null || name.length() < 2) {
            return name;
        }
        return name.charAt(0) + repeat("*", name.length() - 1);
    }

    /**
     * 邮箱脱敏 保留前缀首字符和 @ 后域名
     *
     * @param email 邮箱
     * @return 脱敏后的邮箱
     */
    public static String email(String email) {
        if (email == null || !email.contains("@")) {
            return email;
        }
        int atIndex = email.indexOf("@");
        if (atIndex < 2) {
            return email;
        }
        return email.charAt(0) + repeat("*", atIndex - 1) + email.substring(atIndex);
    }

    /**
     * 地址脱敏 保留省市区，其余用 * 替代
     *
     * @param address 地址
     * @param keepLength 保留前多少位
     * @return 脱敏后的地址
     */
    public static String address(String address, int keepLength) {
        if (address == null || address.length() <= keepLength) {
            return address;
        }
        return address.substring(0, keepLength)
                + repeat("*", Math.min(address.length() - keepLength, 10));
    }

    /**
     * 自定义脱敏
     *
     * @param data 原始数据
     * @param prefixKeep 前面保留位数
     * @param suffixKeep 后面保留位数
     * @param maskChar 脱敏字符
     * @return 脱敏后的数据
     */
    public static String custom(String data, int prefixKeep, int suffixKeep, char maskChar) {
        if (data == null || data.length() <= prefixKeep + suffixKeep) {
            return data;
        }
        String prefix = data.substring(0, prefixKeep);
        String suffix = data.substring(data.length() - suffixKeep);
        int maskLength = data.length() - prefixKeep - suffixKeep;
        return prefix + repeat(String.valueOf(maskChar), maskLength) + suffix;
    }

    /**
     * 判断是否为手机号
     *
     * @param phone 手机号
     * @return 是否为手机号
     */
    public static boolean isPhone(String phone) {
        if (phone == null) {
            return false;
        }
        Pattern pattern = Pattern.compile("^1[3-9]\\d{9}$");
        return pattern.matcher(phone).matches();
    }

    /**
     * 判断是否为身份证号
     *
     * @param idCard 身份证号
     * @return 是否为身份证号
     */
    public static boolean isIdCard(String idCard) {
        if (idCard == null) {
            return false;
        }
        Pattern pattern =
                Pattern.compile(
                        "^[1-9]\\d{5}(18|19|20)\\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\\d|3[01])\\d{3}[\\dXx]$");
        return pattern.matcher(idCard).matches();
    }

    private static String repeat(String str, int times) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < times; i++) {
            sb.append(str);
        }
        return sb.toString();
    }
}
