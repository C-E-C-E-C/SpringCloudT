package org.example.product.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import java.time.LocalDateTime;
import org.example.product.entity.Product;
import org.example.product.mapper.ProductMapper;
import org.example.product.service.ProductService;
import org.springframework.stereotype.Service;

/**
 * 商品业务实现。
 */
@Service
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product> implements ProductService {

    @Override
    public Page<Product> pageProduct(Integer pageNum, Integer pageSize, String name, Integer categoryId, Integer status) {
        Page<Product> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Product> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(name != null && !name.isBlank(), Product::getName, name)
                .eq(categoryId != null, Product::getCategoryId, categoryId)
                .eq(status != null, Product::getStatus, status)
                .orderByDesc(Product::getUpdateTime)
                .orderByDesc(Product::getCreateTime)
                .orderByDesc(Product::getId);
        return page(page, queryWrapper);
    }

    @Override
    public boolean save(Product entity) {
        if (entity.getStatus() == null) {
            entity.setStatus(1);
        }
        if (entity.getStock() == null) {
            entity.setStock(0);
        }
        if (entity.getCreateTime() == null) {
            entity.setCreateTime(LocalDateTime.now());
        }
        entity.setUpdateTime(LocalDateTime.now());
        return super.save(entity);
    }

    @Override
    public boolean updateById(Product entity) {
        entity.setUpdateTime(LocalDateTime.now());
        return super.updateById(entity);
    }
}