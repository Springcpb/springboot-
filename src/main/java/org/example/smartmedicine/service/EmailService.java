package org.example.smartmedicine.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    // 存储验证码：<邮箱, 验证码信息>
    private static final ConcurrentHashMap<String, CaptchaInfo> captchaStore = new ConcurrentHashMap<>();

    /**
     * 生成并发送验证码到指定邮箱
     */
    public void sendCaptcha(String toEmail) throws MessagingException {
        // 生成6位随机验证码
        String captcha = generateCaptcha();

        // 存储验证码（有效期5分钟）
        captchaStore.put(toEmail, new CaptchaInfo(captcha, System.currentTimeMillis()));

        // 构建邮件内容
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setFrom(fromEmail);
        helper.setTo(toEmail);
        helper.setSubject("【药品管理系统】注册验证码");
        helper.setText(buildEmailContent(captcha), true);

        // 发送邮件
        mailSender.send(message);
    }

    /**
     * 验证用户输入的验证码
     */
    public boolean verifyCaptcha(String email, String inputCaptcha) {
        CaptchaInfo info = captchaStore.get(email);

        if (info == null) {
            return false; // 没有发送过验证码
        }

        // 检查是否过期（5分钟）
        if (System.currentTimeMillis() - info.getCreateTime() > 5 * 60 * 1000) {
            captchaStore.remove(email);
            return false;
        }

        // 验证验证码（忽略大小写）
        return info.getCaptcha().equalsIgnoreCase(inputCaptcha);
    }

    /**
     * 删除已使用的验证码
     */
    public void removeCaptcha(String email) {
        captchaStore.remove(email);
    }

    /**
     * 生成6位随机数字验证码
     */
    private String generateCaptcha() {
        Random random = new Random();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }

    /**
     * 构建邮件HTML内容
     */
    private String buildEmailContent(String captcha) {
        return "<!DOCTYPE html>" +
                "<html>" +
                "<head>" +
                "<meta charset='UTF-8'>" +
                "<style>" +
                "body { font-family: Arial, sans-serif; background-color: #f5f5f5; padding: 20px; }" +
                ".container { max-width: 600px; margin: 0 auto; background-color: white; padding: 30px; border-radius: 10px; box-shadow: 0 2px 10px rgba(0,0,0,0.1); }" +
                ".header { text-align: center; color: #667eea; margin-bottom: 30px; }" +
                ".captcha-box { background-color: #f0f0f0; padding: 20px; text-align: center; border-radius: 5px; margin: 20px 0; }" +
                ".captcha-code { font-size: 36px; font-weight: bold; color: #667eea; letter-spacing: 10px; }" +
                ".footer { color: #999; font-size: 12px; margin-top: 30px; text-align: center; }" +
                "</style>" +
                "</head>" +
                "<body>" +
                "<div class='container'>" +
                "<div class='header'>" +
                "<h1>💊 药品管理系统</h1>" +
                "<p>欢迎注册！</p>" +
                "</div>" +
                "<p>您好！</p>" +
                "<p>您正在注册药品管理系统账号，请使用以下验证码完成验证：</p>" +
                "<div class='captcha-box'>" +
                "<div class='captcha-code'>" + captcha + "</div>" +
                "</div>" +
                "<p style='color: #ff6b6b;'>⚠️ 验证码有效期为 5 分钟，请勿泄露给他人</p>" +
                "<p>如果这不是您的操作，请忽略此邮件。</p>" +
                "<div class='footer'>" +
                "<p>此邮件由系统自动发送，请勿回复</p>" +
                "<p>&copy; 2026 药品管理系统</p>" +
                "</div>" +
                "</div>" +
                "</body>" +
                "</html>";
    }

    /**
     * 验证码信息内部类
     */
    private static class CaptchaInfo {
        private String captcha;
        private long createTime;

        public CaptchaInfo(String captcha, long createTime) {
            this.captcha = captcha;
            this.createTime = createTime;
        }

        public String getCaptcha() {
            return captcha;
        }

        public long getCreateTime() {
            return createTime;
        }
    }
}

