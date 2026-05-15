package com.ai.cloud.rbac.controller;

import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ai.cloud.common.core.response.EnhancedResult;
import com.ai.cloud.common.security.exception.ValidationException;
import com.ai.cloud.common.util.PasswordStrengthUtil;
import com.ai.cloud.common.web.controller.BaseController;
import com.ai.cloud.rbac.api.dto.ForgotPasswordDto;
import com.ai.cloud.rbac.api.dto.SendCodeDto;
import com.ai.cloud.rbac.dao.entity.User;
import com.ai.cloud.rbac.service.IMailService;
import com.ai.cloud.rbac.service.IUserService;
import com.ai.cloud.rbac.service.IVerificationCodeService;
import com.ai.cloud.rbac.service.PasswordService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 忘记密码控制器 提供验证码发送、密码重置等API接口
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Slf4j
@RestController
@RequestMapping("/rbac/forgot-password")
@RequiredArgsConstructor
public class ForgotPasswordController extends BaseController {

    private final IVerificationCodeService verificationCodeService;
    private final IUserService userService;
    private final IMailService mailService;
    private final PasswordService passwordService;

    @Value("${app.forgot-password.expire-minutes:5}")
    private int forgotPasswordExpireMinutes;

    /** 请求发送忘记密码验证码 */
    @PostMapping("/send-code")
    public EnhancedResult<String> sendForgotPasswordCode(@RequestBody SendCodeDto sendCodeDto) {

        String email = sendCodeDto.getEmail();

        // 检查用户是否存在 (统一返回消息，防止邮箱枚举)
        User user = userService.lambdaQuery().eq(User::getEmail, email).one();

        // 无论用户是否存在，都返回相同消息，防止攻击者枚举邮箱
        if (user != null) {
            // 生成验证码
            String code =
                    verificationCodeService.generateCode(
                            email, "FORGOT_PASSWORD", forgotPasswordExpireMinutes);

            // 发送验证码邮件
            mailService.sendForgotPasswordCode(email, code);
        }

        return EnhancedResult.success("如果该邮箱已注册，验证码已发送");
    }

    /** 验证验证码 */
    @PostMapping("/verify-code")
    public EnhancedResult<String> verifyCode(
            @RequestParam String email, @RequestParam String code) {

        verificationCodeService.validateCode(email, "FORGOT_PASSWORD", code);
        return EnhancedResult.success("验证码验证通过");
    }

    /** 重置密码 */
    @PostMapping("/reset-password")
    public EnhancedResult<String> resetPassword(
            @Valid @RequestBody ForgotPasswordDto forgotPasswordDto) {

        // 验证两次密码是否一致
        if (!forgotPasswordDto.getNewPassword().equals(forgotPasswordDto.getConfirmNewPassword())) {
            throw new ValidationException("新密码与确认密码不一致");
        }

        // 验证密码复杂度
        if (!PasswordStrengthUtil.isValidPassword(forgotPasswordDto.getNewPassword())) {
            throw new ValidationException("密码必须包含大小写字母、数字和特殊字符，且长度不少于8位");
        }

        userService.resetPasswordWithVerification(forgotPasswordDto);

        // 发送密码重置成功通知 (异步)
        try {
            mailService.sendPasswordResetSuccess(
                    forgotPasswordDto.getEmail(),
                    userService
                            .lambdaQuery()
                            .eq(User::getEmail, forgotPasswordDto.getEmail())
                            .one()
                            .getUsername());
        } catch (Exception e) {
            log.warn("密码重置成功通知邮件发送失败: {}", e.getMessage());
        }

        return EnhancedResult.success("密码重置成功");
    }
}
