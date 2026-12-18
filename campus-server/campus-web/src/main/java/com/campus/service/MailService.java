package com.campus.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

/**
 * QQ邮箱验证码发送。账号与授权码在 application-dev.yml 中填写。
 */
@Service
@Slf4j
public class MailService {

    private static final String BRAND = "校园智慧外卖";

    @Autowired(required = false)
    private JavaMailSender mailSender;

    @Value("${campus.mail.username:}")
    private String username;

    @Value("${campus.mail.auth-code:}")
    private String authCode;

    public boolean isConfigured() {
        return notBlank(username) && notBlank(authCode) && mailSender != null;
    }

    /**
     * 发送验证码邮件。
     *
     * @param to    收件邮箱
     * @param code  验证码
     * @param scene 场景：register 注册，login 登录，reset 找回密码
     */
    public void sendCode(String to, String code, String scene) {
        if (!isConfigured()) {
            throw new IllegalStateException("QQ邮箱未配置");
        }
        boolean login = "login".equalsIgnoreCase(scene);
        boolean reset = "reset".equalsIgnoreCase(scene);
        String action = reset ? "找回密码" : (login ? "登录" : "注册");
        String subject = "【" + BRAND + "】" + action + "验证码";
        String purpose = reset
                ? "你正在找回" + BRAND + "账号密码"
                : "你正在" + action + BRAND + "管理系统";
        String plain = "同学你好：\n\n"
                + purpose + "，本次验证码为：" + code + "\n\n"
                + "验证码 5 分钟内有效，请勿转发给他人。\n\n"
                + "如非本人操作，请忽略本邮件，你的账号不会被更改。\n\n"
                + "本邮件由系统自动发送，请勿直接回复。";

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(new InternetAddress(username, BRAND, "UTF-8"));
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(plain, buildHtml(purpose, code));
            mailSender.send(message);
            log.info("{}验证码已发送至 {}", action, to);
        } catch (Exception e) {
            log.error("验证码邮件发送失败，收件人={}", to, e);
            throw new IllegalStateException("验证码邮件发送失败", e);
        }
    }

    private String buildHtml(String purpose, String code) {
        return "<!DOCTYPE html>"
                + "<html><head><meta charset=\"UTF-8\"></head>"
                + "<body style=\"margin:0;padding:0;background:#f3f8f5;font-family:-apple-system,BlinkMacSystemFont,'Segoe UI','Microsoft YaHei',Arial,sans-serif;color:#24342c;\">"
                + "<div style=\"max-width:560px;margin:0 auto;padding:28px 14px;\">"
                + "<div style=\"background:#1f8a5f;border-radius:16px 16px 0 0;padding:24px 28px;color:#ffffff;\">"
                + "<div style=\"font-size:20px;font-weight:700;letter-spacing:1px;\">" + BRAND + "</div>"
                + "<div style=\"font-size:11px;letter-spacing:2px;opacity:.8;margin-top:4px;\">CAMPUS DELIVERY</div>"
                + "</div>"
                + "<div style=\"background:#ffffff;padding:30px 28px;border-radius:0 0 16px 16px;box-shadow:0 8px 24px rgba(23,60,45,.08);\">"
                + "<p style=\"margin:0 0 16px;font-size:15px;\">同学你好：</p>"
                + "<p style=\"margin:0 0 18px;font-size:14px;line-height:1.8;\">" + purpose + "，本次验证码为：</p>"
                + "<div style=\"margin:0 0 18px;padding:16px 12px;text-align:center;background:#f0f8f4;border:1px dashed #9fd3ba;border-radius:12px;color:#1f8a5f;font-size:34px;font-weight:800;letter-spacing:8px;\">" + code + "</div>"
                + "<p style=\"margin:0 0 16px;font-size:14px;line-height:1.8;\">验证码 <strong>5 分钟</strong>内有效，请勿转发给他人。</p>"
                + "<div style=\"padding:12px 14px;background:#f6faf7;border-radius:10px;color:#6b7b72;font-size:12px;line-height:1.7;\">如非本人操作，请忽略本邮件，你的账号不会被更改。</div>"
                + "<p style=\"margin:22px 0 0;color:#8a9a92;font-size:12px;\">" + BRAND + " · 让每一顿饭准时到达</p>"
                + "</div>"
                + "<div style=\"padding:16px 8px 0;text-align:center;color:#9aa8a1;font-size:11px;line-height:1.6;\">本邮件由系统自动发送，请勿直接回复。<br>请勿将验证码告知他人，谨防诈骗。</div>"
                + "</div></body></html>";
    }

    private boolean notBlank(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
