package org.example.pay.entity;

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
 * 支付记录实体。
 */
@Data
@Schema(description = "支付记录表")
@TableName("pay_record")
public class PayRecord implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 支付ID。
     */
    @Schema(description = "支付ID")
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
     * 支付金额。
     */
    @Schema(description = "支付金额")
    private BigDecimal payAmount;

    /**
     * 支付方式 1-微信 2-支付宝。
     */
    @Schema(description = "支付方式 1-微信 2-支付宝")
    private Integer payType;

    /**
     * 支付状态 0-待支付 1-支付成功 2-支付失败。
     */
    @Schema(description = "支付状态 0-待支付 1-支付成功 2-支付失败")
    private Integer payStatus;

    /**
     * 第三方交易号。
     */
    @Schema(description = "第三方交易号")
    private String transactionId;

    /**
     * 创建时间。
     */
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    /**
     * 支付完成时间。
     */
    @Schema(description = "支付完成时间")
    private LocalDateTime payTime;
}