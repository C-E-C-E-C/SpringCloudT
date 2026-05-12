package org.example.product.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.io.Serializable;
import java.time.LocalDateTime;


import lombok.extern.slf4j.Slf4j;
import org.example.product.entity.ProductCategory;
import org.example.product.mapper.ProductCategoryMapper;
import org.example.product.service.ProductCategoryService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;


@Slf4j

/**
 * 商品分类业务实现。
 */
@Service
public class ProductCategoryServiceImpl extends ServiceImpl<ProductCategoryMapper, ProductCategory> implements ProductCategoryService {

    @Override
    public Page<ProductCategory> pageCategory(Integer pageNum, Integer pageSize, Integer parentId, Integer status) {
       log.warn(
           "[pageCategory] 实际执行查库（若同参数重复出现说明缓存未命中） pageNum={}, pageSize={}, parentId={}, status={}, cacheKey≈{}-{}-{}-{}",
           pageNum, pageSize, parentId, status,
           pageNum, pageSize, parentId, status
   );
        Page<ProductCategory> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ProductCategory> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(parentId != null, ProductCategory::getParentId, parentId)
                .eq(status != null, ProductCategory::getStatus, status)
                .orderByAsc(ProductCategory::getSort)
                .orderByDesc(ProductCategory::getCreateTime)
                .orderByDesc(ProductCategory::getId);
        return page(page, queryWrapper);
    }
    @CacheEvict(cacheNames = "productCategoryPage", allEntries = true)
    @Override
    public boolean save(ProductCategory entity) {
        if (entity.getParentId() == null) {
            entity.setParentId(0);
        }
        if (entity.getSort() == null) {
            entity.setSort(0);
        }
        if (entity.getStatus() == null) {
            entity.setStatus(1);
        }
        if (entity.getCreateTime() == null) {
            entity.setCreateTime(LocalDateTime.now());
        }
        return super.save(entity);
    }
    
    @CacheEvict(cacheNames = "productCategoryPage", allEntries = true)
    @Override
    public boolean updateById(ProductCategory entity) {
        return super.updateById(entity);
    }
    @CacheEvict(cacheNames = "productCategoryPage", allEntries = true)
    @Override
    public boolean removeById(Serializable id) {
        return super.removeById(id);
    }
}