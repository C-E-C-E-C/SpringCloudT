package org.example.product.entity;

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
 * 商品实体。
 */
@Data
@Schema(description = "商品表")
@TableName("product")
public class Product implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 商品ID。
     */
    @Schema(description = "商品ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 商品名称。
     */
    @Schema(description = "商品名称")
    private String name;

    /**
     * 分类ID。
     */
    @Schema(description = "分类ID")
    private Integer categoryId;

    /**
     * 销售价。
     */
    @Schema(description = "销售价")
    private BigDecimal price;

    /**
     * 市场价/划线价。
     */
    @Schema(description = "市场价/划线价")
    private BigDecimal marketPrice;

    /**
     * 库存。
     */
    @Schema(description = "库存")
    private Integer stock;

    /**
     * 商品主图。
     */
    @Schema(description = "商品主图")
    private String mainImage;

    /**
     * 轮播图，多个用逗号分隔。
     */
    @Schema(description = "轮播图，多个用逗号分隔")
    private String sliderImages;

    /**
     * 商品详情。
     */
    @Schema(description = "商品详情")
    private String detail;

    /**
     * 状态，1-上架，0-下架。
     */
    @Schema(description = "状态 1-上架 0-下架")
    private Integer status;

    /**
     * 商家/农户ID（冗余）。
     */
    @Schema(description = "商家/农户ID（冗余）")
    private Long farmerId;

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