package org.example.product.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.io.Serializable;
import java.time.LocalDateTime;
import org.example.product.entity.Product;
import org.example.product.mapper.ProductMapper;
import org.example.product.service.ProductService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import lombok.extern.slf4j.Slf4j;
/**
 * 商品业务实现。
 */
@Slf4j
@Service
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product> implements ProductService {


    @Override
    public Page<Product> pageProduct(Integer pageNum, Integer pageSize, String name, Integer categoryId, Integer status) {
        
        log.warn(
            "[pageProduct] 实际执行查库（若同参数重复出现说明缓存未命中） pageNum={}, pageSize={}, name={}, categoryId={}, status={}, cacheKey≈{}-{}-{}-{}-{}",
            pageNum, pageSize, name, categoryId, status,
            pageNum, pageSize, name, categoryId, status
    );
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


    @CacheEvict(cacheNames = "productPageProduct",allEntries = true)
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

    @CacheEvict(cacheNames = "productPageProduct", allEntries = true)
    @Override
    public boolean updateById(Product entity) {
        return super.updateById(entity);
    }
    @CacheEvict(cacheNames = "productPageProduct", allEntries = true)
    @Override
    public boolean removeById(Serializable id) {
        return super.removeById(id);
    }
}