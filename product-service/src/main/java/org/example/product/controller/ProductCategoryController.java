package org.example.product.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.example.common.pojo.Result;
import org.example.product.entity.ProductCategory;
import org.example.product.service.ProductCategoryService;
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
 * 商品分类控制层。
 */
@RestController
@RequestMapping("/api/product-category")
@Tag(name = "商品分类管理")
public class ProductCategoryController {

    private final ProductCategoryService productCategoryService;

    public ProductCategoryController(ProductCategoryService productCategoryService) {
        this.productCategoryService = productCategoryService;
    }

    /**
     * 新增分类。
     */
    @PostMapping
    @Operation(summary = "新增商品分类")
    public Result<Boolean> save(@RequestBody ProductCategory category) {
        return Result.success(productCategoryService.save(category));
    }

    /**
     * 修改分类。
     */
    @PutMapping
    @Operation(summary = "修改商品分类")
    public Result<Boolean> update(@RequestBody ProductCategory category) {
        if (category.getId() == null) {
            return Result.fail("分类ID不能为空");
        }
        return Result.success(productCategoryService.updateById(category));
    }

    /**
     * 根据ID查询分类。
     */
    @GetMapping("/{id}")
    @Operation(summary = "根据ID查询商品分类")
    public Result<ProductCategory> getById(@PathVariable(name = "id") Integer id) {
        return Result.success(productCategoryService.getById(id));
    }

    /**
     * 分页查询分类。
     */
    @GetMapping("/page")
    @Operation(summary = "分页查询商品分类")
    public Result<Page<ProductCategory>> page(
            @RequestParam(name = "pageNum", defaultValue = "1") Integer pageNum,
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(name = "parentId", required = false) Integer parentId,
            @RequestParam(name = "status", required = false) Integer status) {
        return Result.success(productCategoryService.pageCategory(pageNum, pageSize, parentId, status));
    }

    /**
     * 删除分类。
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除商品分类")
    public Result<Boolean> delete(@PathVariable(name = "id") Integer id) {
        return Result.success(productCategoryService.removeById(id));
    }
}