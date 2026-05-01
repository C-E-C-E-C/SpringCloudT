package org.example.cart.entity;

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
 * 购物车实体。
 */
@Data
@Schema(description = "购物车表")
@TableName("cart")
public class Cart implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 购物车ID。
     */
    @Schema(description = "购物车ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID。
     */
    @Schema(description = "用户ID")
    private Integer userId;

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
     * 加入购物车时价格。
     */
    @Schema(description = "加入购物车时价格")
    private BigDecimal price;

    /**
     * 购买数量。
     */
    @Schema(description = "购买数量")
    private Integer quantity;

    /**
     * 是否选中 1-是 0-否。
     */
    @Schema(description = "是否选中 1-是 0-否")
    private Integer selected;

    /**
     * 创建时间。
     */
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    /**
     * 更新时间。
     */
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}