package org.example.product.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.example.common.pojo.Result;
import org.example.product.entity.ProductSubImage;
import org.example.product.service.ProductSubImageService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 商品副图控制层。
 */
@RestController
@RequestMapping("/api/product-sub-image")
@Tag(name = "商品副图管理")
public class ProductSubImageController {

    private final ProductSubImageService productSubImageService;

    public ProductSubImageController(ProductSubImageService productSubImageService) {
        this.productSubImageService = productSubImageService;
    }

    /**
     * 新增副图。
     */
    @PostMapping
    @Operation(summary = "新增商品副图")
    public Result<Boolean> save(@RequestBody ProductSubImage subImage) {
        return Result.success(productSubImageService.save(subImage));
    }

    /**
     * 修改副图。
     */
    @PutMapping
    @Operation(summary = "修改商品副图")
    public Result<Boolean> update(@RequestBody ProductSubImage subImage) {
        if (subImage.getId() == null) {
            return Result.fail("副图ID不能为空");
        }
        return Result.success(productSubImageService.updateById(subImage));
    }

    /**
     * 根据ID查询副图。
     */
    @GetMapping("/{id}")
    @Operation(summary = "根据ID查询商品副图")
    public Result<ProductSubImage> getById(@PathVariable(name = "id") Integer id) {
        return Result.success(productSubImageService.getById(id));
    }

    /**
     * 分页查询副图。
     */
    @GetMapping("/page")
    @Operation(summary = "分页查询商品副图")
    public Result<Page<ProductSubImage>> page(
            @RequestParam(name = "pageNum", defaultValue = "1") Integer pageNum,
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(name = "productId", required = false) Long productId) {
        return Result.success(productSubImageService.pageSubImage(pageNum, pageSize, productId));
    }

    /**
     * 删除副图。
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除商品副图")
    public Result<Boolean> delete(@PathVariable(name = "id") Integer id) {
        return Result.success(productSubImageService.removeById(id));
    }
}