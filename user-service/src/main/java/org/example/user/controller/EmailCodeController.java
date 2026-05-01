package org.example.user.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.example.common.pojo.Result;
import org.example.user.dto.SendCodeRequest;
import org.example.user.service.EmailService;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Random;
import java.util.concurrent.TimeUnit;

/**
 * 邮件验证码控制器。
 */
@Slf4j
@RestController
@RequestMapping("/api/email-code")
@Tag(name = "邮件验证码管理")
public class EmailCodeController {

    private final EmailService emailService;
    private final StringRedisTemplate redisTemplate;

    public EmailCodeController(EmailService emailService, StringRedisTemplate redisTemplate) {
        this.emailService = emailService;
        this.redisTemplate = redisTemplate;
    }

    /**
     * 发送验证码。
     */
    @PostMapping("/send")
    @Operation(summary = "发送验证码")
    public Result<Boolean> sendCode(@RequestBody SendCodeRequest request) {
        if (request == null || request.getEmail() == null || request.getEmail().isBlank()) {
            return Result.fail("邮箱不能为空");
        }

        // 验证邮箱格式
        if (!request.getEmail().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+[A-Za-z]{2,}$")) {
            return Result.fail("邮箱格式不正确");
        }

        String email = request.getEmail();
        String key = "email:code:" + email;

        // 检查是否在60秒内重复发送
        String lastSendTime = redisTemplate.opsForValue().get(key + ":time");
        if (lastSendTime != null) {
            return Result.fail("验证码发送过于频繁，请稍后再试");
        }

        // 生成6位随机验证码
        String code = String.format("%06d", new Random().nextInt(999999));

        // 存储验证码，有效期5分钟
        redisTemplate.opsForValue().set(key, code, 5, TimeUnit.MINUTES);
        // 存储发送时间，防止重复发送
        redisTemplate.opsForValue().set(key + ":time", "1", 60, TimeUnit.SECONDS);

        // 发送邮件
        emailService.sendVerificationCode(email, code);

        return Result.success(true);
    }
}
