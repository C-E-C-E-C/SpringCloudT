package org.example.product.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import org.example.product.entity.ProductCategory;

/**
 * 商品分类业务接口。
 */
public interface ProductCategoryService extends IService<ProductCategory> {

    /**
     * 分页查询商品分类。
     *
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @param parentId 父分类ID
     * @param status 状态
     * @return 分页结果
     */
    Page<ProductCategory> pageCategory(Integer pageNum, Integer pageSize, Integer parentId, Integer status);
}