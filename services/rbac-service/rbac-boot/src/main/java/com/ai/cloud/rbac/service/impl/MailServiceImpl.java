package com.ai.cloud.rbac.service.impl;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import com.ai.cloud.rbac.service.IMailService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 邮件服务实现类 提供邮件发送等业务逻辑
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MailServiceImpl implements IMailService {

    private final JavaMailSender mailSender;

    @Qualifier("mailExecutor")
    private final Executor mailExecutor;

    @Value("${spring.mail.username:#{null}}")
    private String from;

    @Override
    public CompletableFuture<Boolean> sendForgotPasswordCode(String to, String code) {

        return CompletableFuture.supplyAsync(
                () -> {
                    try {
                        MimeMessage mimeMessage = mailSender.createMimeMessage();
                        MimeMessageHelper helper =
                                new MimeMessageHelper(mimeMessage, true, "UTF-8");

                        helper.setTo(to);
                        helper.setSubject("【AI系统】密码重置验证码");

                        String htmlContent = buildForgotPasswordEmailContent(code);
                        helper.setText(htmlContent, true);

                        if (from != null && !from.isEmpty()) {
                            helper.setFrom(from);
                        }

                        mailSender.send(mimeMessage);
                        log.info("忘记密码验证码邮件发送成功，收件人：{}", to);
                        return true;
                    } catch (MessagingException e) {
                        log.error("发送忘记密码验证码邮件失败", e);
                        return false;
                    } catch (Exception e) {
                        log.error("发送邮件失败", e);
                        return false;
                    }
                },
                mailExecutor);
    }

    @Override
    public CompletableFuture<Boolean> sendPasswordResetSuccess(String to, String username) {

        return CompletableFuture.supplyAsync(
                () -> {
                    try {
                        MimeMessage mimeMessage = mailSender.createMimeMessage();
                        MimeMessageHelper helper =
                                new MimeMessageHelper(mimeMessage, true, "UTF-8");

                        helper.setTo(to);
                        helper.setSubject("【AI系统】密码重置成功通知");

                        String htmlContent = buildPasswordResetSuccessContent(username);
                        helper.setText(htmlContent, true);

                        if (from != null && !from.isEmpty()) {
                            helper.setFrom(from);
                        }

                        mailSender.send(mimeMessage);
                        log.info("密码重置成功通知邮件发送成功，收件人：{}", to);
                        return true;
                    } catch (MessagingException e) {
                        log.error("发送密码重置成功通知邮件失败", e);
                        return false;
                    } catch (Exception e) {
                        log.error("发送邮件失败", e);
                        return false;
                    }
                },
                mailExecutor);
    }

    private String buildForgotPasswordEmailContent(String code) {

        return "<!DOCTYPE html><html><head>    <meta charset='UTF-8'>    <title>密码重置验证码</title>"
                + "</head><body style='font-family: Arial, sans-serif; margin: 0; padding: 20px;"
                + " background-color: #f5f5f5;'>    <div style='max-width: 600px; margin: 0"
                + " auto; background-color: white; border-radius: 8px; box-shadow: 0 2px 10px"
                + " rgba(0,0,0,0.1);'>        <div style='padding: 30px; text-align: center;'>  "
                + "          <h1 style='color: #333; margin-bottom: 20px;'>密码重置验证码</h1>         "
                + "   <p style='color: #666; font-size: 16px; line-height: 1.6; margin-bottom:"
                + " 30px;'>                您正在申请重置AI系统账户的密码，请在页面中输入以下验证码完成验证：            </p>   "
                + "         <div style='background-color: #f8f9fa; padding: 20px; border-radius:"
                + " 6px; margin: 20px 0;'>                <span style='font-size: 32px;"
                + " font-weight: bold; color: #007bff; letter-spacing: 5px;'>"
                + code
                + "</span>"
                + "            </div>"
                + "            <p style='color: #999; font-size: 14px; margin-top: 30px;'>"
                + "                此验证码将在5分钟内失效，请尽快使用。<br>"
                + "                如非本人操作，请忽略此邮件。"
                + "            </p>"
                + "        </div>"
                + "    </div>"
                + "</body>"
                + "</html>";
    }

    private String buildPasswordResetSuccessContent(String username) {

        return "<!DOCTYPE html><html><head>    <meta charset='UTF-8'>    <title>密码重置成功</title>"
                + "</head><body style='font-family: Arial, sans-serif; margin: 0; padding: 20px;"
                + " background-color: #f5f5f5;'>    <div style='max-width: 600px; margin: 0"
                + " auto; background-color: white; border-radius: 8px; box-shadow: 0 2px 10px"
                + " rgba(0,0,0,0.1);'>        <div style='padding: 30px; text-align: center;'>  "
                + "          <h1 style='color: #333; margin-bottom: 20px;'>密码重置成功</h1>          "
                + "  <p style='color: #666; font-size: 16px; line-height: 1.6; margin-bottom:"
                + " 30px;'>                尊敬的 "
                + username
                + "，您的AI系统账户密码已成功重置。            </p>            <div style='background-color:"
                + " #d4edda; padding: 15px; border-radius: 6px; margin: 20px 0; border-left: 4px"
                + " solid #28a745;'>                <p style='margin: 0; color: #155724; font-size:"
                + " 14px;'>                    <strong>安全提示：</strong><br>                   "
                + " 如果您没有进行密码重置操作，请立即联系客服或修改密码。                </p>            </div>            <p"
                + " style='color: #999; font-size: 14px; margin-top: 30px;'>               "
                + " 如需帮助，请联系我们的客服团队。            </p>        </div>    </div></body></html>";
    }
}
