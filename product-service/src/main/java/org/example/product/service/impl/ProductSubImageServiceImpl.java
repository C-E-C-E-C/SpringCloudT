package org.example.product.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.example.product.entity.ProductSubImage;
import org.example.product.mapper.ProductSubImageMapper;
import org.example.product.service.ProductSubImageService;
import org.springframework.stereotype.Service;

/**
 * 商品副图业务实现。
 */
@Service
public class ProductSubImageServiceImpl extends ServiceImpl<ProductSubImageMapper, ProductSubImage> implements ProductSubImageService {

    @Override
    public Page<ProductSubImage> pageSubImage(Integer pageNum, Integer pageSize, Long productId) {
        Page<ProductSubImage> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ProductSubImage> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(productId != null, ProductSubImage::getProductId, productId)
                .orderByAsc(ProductSubImage::getSort)
                .orderByDesc(ProductSubImage::getId);
        return page(page, queryWrapper);
    }
}