package org.example.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 忘记密码 / 重置密码请求。
 */
@Data
@Schema(description = "重置密码请求")
public class UserResetPasswordRequest {

    @Schema(description = "注册邮箱", required = true)
    private String email;

    @Schema(description = "邮箱验证码", required = true)
    private String code;

    @Schema(description = "新密码", required = true)
    private String newPassword;
}
