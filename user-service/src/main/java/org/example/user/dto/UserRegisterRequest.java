package org.example.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 用户注册请求参数。
 */
@Data
@Schema(description = "用户注册请求参数")
public class UserRegisterRequest {

    /**
     * 用户名。
     */
    @Schema(description = "用户名", required = true)
    private String username;

    /**
     * 密码。
     */
    @Schema(description = "密码", required = true)
    private String password;

    /**
     * 邮箱。
     */
    @Schema(description = "邮箱", required = true)
    private String email;

    /**
     * 验证码。
     */
    @Schema(description = "验证码", required = true)
    private String code;
}
