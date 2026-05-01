package org.example.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 发送验证码请求参数。
 */
@Data
@Schema(description = "发送验证码请求参数")
public class SendCodeRequest {

    /**
     * 邮箱地址。
     */
    @Schema(description = "邮箱地址", required = true)
    private String email;
}
