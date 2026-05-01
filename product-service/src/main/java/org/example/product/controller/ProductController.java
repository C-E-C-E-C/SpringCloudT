package org.example.product.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.example.common.pojo.Result;
import org.example.product.entity.Product;
import org.example.product.service.ProductService;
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
 * 商品控制层。
 */
@RestController
@RequestMapping("/api/product")
@Tag(name = "商品管理")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    /**
     * 新增商品。
     */
    @PostMapping
    @Operation(summary = "新增商品")
    public Result<Boolean> save(@RequestBody Product product) {
        return Result.success(productService.save(product));
    }

    /**
     * 修改商品。
     */
    @PutMapping
    @Operation(summary = "修改商品")
    public Result<Boolean> update(@RequestBody Product product) {
        if (product.getId() == null) {
            return Result.fail("商品ID不能为空");
        }
        return Result.success(productService.updateById(product));
    }

    /**
     * 根据ID查询商品。
     */
    @GetMapping("/{id}")
    @Operation(summary = "根据ID查询商品")
    public Result<Product> getById(@PathVariable(name = "id") Long id) {
        return Result.success(productService.getById(id));
    }

    /**
     * 分页查询商品。
     */
    @GetMapping("/page")
    @Operation(summary = "分页查询商品")
    public Result<Page<Product>> page(
            @RequestParam(name = "pageNum", defaultValue = "1") Integer pageNum,
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(name = "name", required = false) String name,
            @RequestParam(name = "categoryId", required = false) Integer categoryId,
            @RequestParam(name = "status", required = false) Integer status) {
        return Result.success(productService.pageProduct(pageNum, pageSize, name, categoryId, status));
    }

    /**
     * 删除商品。
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除商品")
    public Result<Boolean> delete(@PathVariable(name = "id") Long id) {
        return Result.success(productService.removeById(id));
    }
}