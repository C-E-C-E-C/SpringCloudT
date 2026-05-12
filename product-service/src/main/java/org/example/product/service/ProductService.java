package org.example.product.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import org.example.product.entity.Product;
import org.springframework.cache.annotation.Cacheable;

/**
 * 商品业务接口。
 */
public interface ProductService extends IService<Product> {

    /**
     * 分页查询商品。
     *
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @param name 商品名称关键字
     * @param categoryId 分类ID
     * @param status 状态
     * @return 分页结果
     */
    @Cacheable(
            cacheNames = "productPageProduct",
            key = "#pageNum + '-' + #pageSize + '-' + #name + '-' + #categoryId + '-' + #status")
    Page<Product> pageProduct(Integer pageNum, Integer pageSize, String name, Integer categoryId, Integer status);
}