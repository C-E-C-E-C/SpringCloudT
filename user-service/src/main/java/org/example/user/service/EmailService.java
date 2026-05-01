package org.example.user.service;

/**
 * 邮件发送服务接口。
 */
public interface EmailService {

    /**
     * 发送验证码邮件。
     *
     * @param email 收件人邮箱
     * @param code 验证码
     */
    void sendVerificationCode(String email, String code);
}
