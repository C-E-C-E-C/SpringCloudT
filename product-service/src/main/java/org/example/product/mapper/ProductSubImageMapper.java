package org.example.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.example.product.entity.ProductSubImage;

/**
 * 商品副图数据访问层。
 */
@Mapper
public interface ProductSubImageMapper extends BaseMapper<ProductSubImage> {
}