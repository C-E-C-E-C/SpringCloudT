package org.example.common.pojo.dto;

import java.math.BigDecimal;
import lombok.Data;

/**
 * 商品服务远程返回的简要字段（与商品接口 JSON 字段名对齐，用于 Feign 反序列化）。
 */
@Data
public class ProductRemoteDTO {

    private Long id;
    private String name;
    private BigDecimal price;
    private Integer stock;
    private Integer status;
    private String mainImage;
}
