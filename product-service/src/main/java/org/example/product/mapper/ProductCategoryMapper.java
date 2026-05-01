package org.example.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.example.product.entity.ProductCategory;

/**
 * 商品分类数据访问层。
 */
@Mapper
public interface ProductCategoryMapper extends BaseMapper<ProductCategory> {
}