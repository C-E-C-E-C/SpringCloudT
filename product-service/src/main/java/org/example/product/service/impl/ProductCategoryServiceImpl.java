package org.example.product.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import java.time.LocalDateTime;
import org.example.product.entity.ProductCategory;
import org.example.product.mapper.ProductCategoryMapper;
import org.example.product.service.ProductCategoryService;
import org.springframework.stereotype.Service;

/**
 * 商品分类业务实现。
 */
@Service
public class ProductCategoryServiceImpl extends ServiceImpl<ProductCategoryMapper, ProductCategory> implements ProductCategoryService {

    @Override
    public Page<ProductCategory> pageCategory(Integer pageNum, Integer pageSize, Integer parentId, Integer status) {
        Page<ProductCategory> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ProductCategory> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(parentId != null, ProductCategory::getParentId, parentId)
                .eq(status != null, ProductCategory::getStatus, status)
                .orderByAsc(ProductCategory::getSort)
                .orderByDesc(ProductCategory::getCreateTime)
                .orderByDesc(ProductCategory::getId);
        return page(page, queryWrapper);
    }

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
}