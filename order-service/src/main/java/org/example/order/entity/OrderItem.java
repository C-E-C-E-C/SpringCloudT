package org.example.order.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import lombok.Data;

/**
 * 订单项实体。
 */
@Data
@Schema(description = "订单项表")
@TableName("order_item")
public class OrderItem implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 订单项ID。
     */
    @Schema(description = "订单项ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 订单ID。
     */
    @Schema(description = "订单ID")
    private Long orderId;

    /**
     * 订单编号。
     */
    @Schema(description = "订单编号")
    private String orderNo;

    /**
     * 商品ID。
     */
    @Schema(description = "商品ID")
    private Long productId;

    /**
     * 商品名称（快照）。
     */
    @Schema(description = "商品名称（快照）")
    private String productName;

    /**
     * 商品图片（快照）。
     */
    @Schema(description = "商品图片（快照）")
    private String productImage;

    /**
     * 购买单价（快照）。
     */
    @Schema(description = "购买单价（快照）")
    private BigDecimal price;

    /**
     * 购买数量。
     */
    @Schema(description = "购买数量")
    private Integer quantity;

    /**
     * 小计金额。
     */
    @Schema(description = "小计金额")
    private BigDecimal totalPrice;
}