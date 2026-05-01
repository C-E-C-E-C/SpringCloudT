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
 * 用户收货地址实体。
 */
@Data
@Schema(description = "用户收货地址表")
@TableName("user_address")
public class UserAddress implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 地址ID。
     */
    @Schema(description = "地址ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 用户ID。
     */
    @Schema(description = "用户ID")
    private Integer userId;

    /**
     * 收件人。
     */
    @Schema(description = "收件人")
    private String receiver;

    /**
     * 收件电话。
     */
    @Schema(description = "收件电话")
    private String phone;

    /**
     * 省。
     */
    @Schema(description = "省")
    private String province;

    /**
     * 市。
     */
    @Schema(description = "市")
    private String city;

    /**
     * 区/县。
     */
    @Schema(description = "区/县")
    private String area;

    /**
     * 详细地址。
     */
    @Schema(description = "详细地址")
    private String detail;

    /**
     * 是否默认，1-是，0-否。
     */
    @Schema(description = "是否默认 1-是 0-否")
    private Integer isDefault;

    /**
     * 创建时间。
     */
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}