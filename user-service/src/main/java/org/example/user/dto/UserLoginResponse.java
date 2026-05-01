package org.example.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 用户登录响应结果。
 */
@Data
@Schema(description = "用户登录响应结果")
public class UserLoginResponse {

    /**
     * 登录令牌。
     */
    @Schema(description = "登录令牌")
    private String token;

    /**
     * 用户ID。
     */
    @Schema(description = "用户ID")
    private Integer userId;

    /**
     * 用户名。
     */
    @Schema(description = "用户名")
    private String username;

    /**
     * 用户昵称。
     */
    @Schema(description = "用户昵称")
    private String nickname;

    /**
     * 头像地址。
     */
    @Schema(description = "头像地址")
    private String avatar;

    /**
     * 角色。
     */
    @Schema(description = "角色")
    private String role;
}