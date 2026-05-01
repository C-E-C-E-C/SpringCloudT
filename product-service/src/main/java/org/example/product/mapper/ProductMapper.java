package org.example.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.example.product.entity.Product;

/**
 * 商品数据访问层。
 */
@Mapper
public interface ProductMapper extends BaseMapper<Product> {
}