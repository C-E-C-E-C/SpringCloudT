package org.example.product.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import org.example.product.entity.ProductSubImage;

/**
 * 商品副图业务接口。
 */
public interface ProductSubImageService extends IService<ProductSubImage> {

    /**
     * 分页查询商品副图。
     *
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @param productId 商品ID
     * @return 分页结果
     */
    Page<ProductSubImage> pageSubImage(Integer pageNum, Integer pageSize, Long productId);
}