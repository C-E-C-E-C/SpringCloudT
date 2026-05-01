package org.example.user.service.impl;

import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.example.user.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

/**
 * 邮件发送服务实现。
 */
@Slf4j
@Service
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String from;

    @Autowired
    public EmailServiceImpl(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Override
    public void sendVerificationCode(String email, String code) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setFrom(from);
            helper.setTo(email);
            helper.setSubject("甜谧时分 - 邮箱验证码");

            String content = """
                <html>
                <body>
                    <div style="font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto; padding: 20px;">
                        <h2 style="color: #ffb6c1;">🍰 甜谧时分</h2>
                        <p>您好！</p>
                        <p>感谢您注册甜谧时分，您的邮箱验证码是：</p>
                        <div style="background: #fff8e1; padding: 20px; text-align: center; border-radius: 10px; margin: 20px 0;">
                            <span style="font-size: 24px; font-weight: bold; color: #ffb6c1;">%s</span>
                        </div>
                        <p>验证码有效期为5分钟，请尽快完成验证。</p>
                        <p>如果这不是您的操作，请忽略此邮件。</p>
                        <p style="color: #999; font-size: 12px; margin-top: 30px;">
                            此邮件由系统自动发送，请勿回复。<br>
                            © 2026 甜谧时分 Sweet Moments. All Rights Reserved.
                        </p>
                    </div>
                </body>
                </html>
                """.formatted(code);

            helper.setText(content, true);
            mailSender.send(message);

            log.info("验证码邮件发送成功，收件人：{}，验证码：{}", email, code);
        } catch (Exception e) {
            log.error("邮件发送失败，收件人：{}", email, e);
            throw new RuntimeException("邮件发送失败，请稍后重试");
        }
    }
}
