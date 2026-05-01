package org.example.product.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serial;
import java.io.Serializable;
import lombok.Data;

/**
 * 商品副图实体。
 */
@Data
@Schema(description = "商品副图表")
@TableName("product_sub_image")
public class ProductSubImage implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * ID。
     */
    @Schema(description = "ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 商品ID。
     */
    @Schema(description = "商品ID")
    private Long productId;

    /**
     * 图片地址。
     */
    @Schema(description = "图片地址")
    private String imageUrl;

    /**
     * 排序。
     */
    @Schema(description = "排序")
    private Integer sort;
}