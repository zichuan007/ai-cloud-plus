package com.ai.cloud.common.util;

import java.util.regex.Pattern;

/** 密码强度工具类 */
public class PasswordStrengthUtil {

    private static final Pattern UPPERCASE_PATTERN = Pattern.compile("[A-Z]");
    private static final Pattern LOWERCASE_PATTERN = Pattern.compile("[a-z]");
    private static final Pattern DIGIT_PATTERN = Pattern.compile("\\d");
    private static final Pattern SPECIAL_CHAR_PATTERN =
            Pattern.compile("[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?]");

    /**
     * 验证密码强度
     *
     * @param password 密码
     * @return 是否符合强度要求
     */
    public static boolean isValidPassword(String password) {
        // 检查长度
        if (password == null || password.length() < 8) {
            return false;
        }

        // 检查是否包含大写字母
        boolean hasUpper = UPPERCASE_PATTERN.matcher(password).find();
        // 检查是否包含小写字母
        boolean hasLower = LOWERCASE_PATTERN.matcher(password).find();
        // 检查是否包含数字
        boolean hasDigit = DIGIT_PATTERN.matcher(password).find();
        // 检查是否包含特殊字符
        boolean hasSpecial = SPECIAL_CHAR_PATTERN.matcher(password).find();

        return hasUpper && hasLower && hasDigit && hasSpecial;
    }

    /**
     * 获取密码强度等级
     *
     * @param password 密码
     * @return 强度等级：WEAK(弱), MEDIUM(中), STRONG(强)
     */
    public static PasswordStrengthLevel getStrengthLevel(String password) {
        if (password == null) {
            return PasswordStrengthLevel.WEAK;
        }

        int score = 0;

        // 长度加分
        if (password.length() >= 8) score++;
        if (password.length() >= 12) score++;

        // 字符类型加分
        if (UPPERCASE_PATTERN.matcher(password).find()) score++;
        if (LOWERCASE_PATTERN.matcher(password).find()) score++;
        if (DIGIT_PATTERN.matcher(password).find()) score++;
        if (SPECIAL_CHAR_PATTERN.matcher(password).find()) score++;

        if (score >= 5) {
            return PasswordStrengthLevel.STRONG;
        } else if (score >= 3) {
            return PasswordStrengthLevel.MEDIUM;
        } else {
            return PasswordStrengthLevel.WEAK;
        }
    }

    public enum PasswordStrengthLevel {
        WEAK,
        MEDIUM,
        STRONG
    }
}
