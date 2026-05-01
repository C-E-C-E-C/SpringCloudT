package org.example.product.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 商品分类实体。
 */
@Data
@Schema(description = "商品分类表")
@TableName("product_category")
public class ProductCategory implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 分类ID。
     */
    @Schema(description = "分类ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 分类名称。
     */
    @Schema(description = "分类名称")
    private String name;

    /**
     * 父分类ID，0=顶级。
     */
    @Schema(description = "父分类ID，0=顶级")
    private Integer parentId;

    /**
     * 排序号。
     */
    @Schema(description = "排序号")
    private Integer sort;

    /**
     * 状态，1-启用，0-禁用。
     */
    @Schema(description = "状态 1-启用 0-禁用")
    private Integer status;

    /**
     * 创建时间。
     */
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}