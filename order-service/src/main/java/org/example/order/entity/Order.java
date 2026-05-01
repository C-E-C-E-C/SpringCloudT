package org.example.order.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 订单实体。
 */
@Data
@Schema(description = "订单表")
@TableName("`order`")
public class Order implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 订单ID。
     */
    @Schema(description = "订单ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 订单编号。
     */
    @Schema(description = "订单编号")
    private String orderNo;

    /**
     * 用户ID。
     */
    @Schema(description = "用户ID")
    private Integer userId;

    /**
     * 订单总金额。
     */
    @Schema(description = "订单总金额")
    private BigDecimal totalAmount;

    /**
     * 实付金额。
     */
    @Schema(description = "实付金额")
    private BigDecimal payAmount;

    /**
     * 支付方式 1-微信 2-支付宝。
     */
    @Schema(description = "支付方式 1-微信 2-支付宝")
    private Integer payType;

    /**
     * 订单状态 0-待支付 1-待发货 2-待收货 3-已完成 4-已关闭。
     */
    @Schema(description = "订单状态 0-待支付 1-待发货 2-待收货 3-已完成 4-已关闭")
    private Integer status;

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
     * 收货地址。
     */
    @Schema(description = "收货地址")
    private String address;

    /**
     * 创建时间。
     */
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    /**
     * 支付时间。
     */
    @Schema(description = "支付时间")
    private LocalDateTime payTime;

    /**
     * 发货时间。
     */
    @Schema(description = "发货时间")
    private LocalDateTime deliveryTime;

    /**
     * 确认收货时间。
     */
    @Schema(description = "确认收货时间")
    private LocalDateTime receiveTime;
}