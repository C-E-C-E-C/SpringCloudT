package org.example.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户信息实体。
 */
@Data
@Schema(description = "用户信息表")
@TableName("user_info")
public class UserInfo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 用户ID，主键。
     */
    @Schema(description = "用户ID，主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 用户名（登录账号）。
     */
    @Schema(description = "用户名（登录账号）")
    private String username;

    /**
     * 密码（加密存储）。
     */
    @Schema(description = "密码（加密存储）")
    private String password;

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
     * 手机号。
     */
    @Schema(description = "手机号")
    private String phone;

    /**
     * 邮箱。
     */
    @Schema(description = "邮箱")
    private String email;

    /**
     * 性别，0-未知，1-男，2-女。
     */
    @Schema(description = "性别 0-未知 1-男 2-女")
    private Integer gender;

    /**
     * 个性签名。
     */
    @Schema(description = "个性签名")
    private String signature;

    /**
     * 角色，user/admin。
     */
    @Schema(description = "角色 user/admin")
    private String role;

    /**
     * 状态，1-正常，0-禁用。
     */
    @Schema(description = "状态 1-正常 0-禁用")
    private Integer status;

    /**
     * 注册时间。
     */
    @Schema(description = "注册时间")
    private LocalDateTime registerTime;

    /**
     * 更新时间。
     */
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}