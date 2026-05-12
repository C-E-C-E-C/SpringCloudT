package org.example.cart.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.example.cart.entity.Cart;
import org.example.cart.service.CartService;
import org.example.common.pojo.Result;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
/**
 * 购物车控制层。
 */
@RestController
@RequestMapping("/api/cart")
@Tag(name = "购物车管理")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    /**
     * 新增购物车商品。
     */
    @PostMapping
    @Operation(summary = "新增购物车商品")
    public Result<Boolean> save(@RequestBody Cart cart) {
        log.info("新增购物车商品");
        cart.setUserId(StpUtil.getLoginIdAsInt());
        return Result.success(cartService.save(cart));
    }

    /**
     * 修改购物车商品。
     */
    @PutMapping
    @Operation(summary = "修改购物车商品")
    public Result<Boolean> update(@RequestBody Cart cart) {
        if (cart.getId() == null) {
            return Result.fail("购物车ID不能为空");
        }
        Cart existing = cartService.getById(cart.getId());
        if (existing == null) {
            return Result.fail("购物车记录不存在");
        }
        if (!existing.getUserId().equals(StpUtil.getLoginIdAsInt())) {
            return Result.fail("无权修改该购物车记录");
        }
        cart.setUserId(StpUtil.getLoginIdAsInt());
        return Result.success(cartService.updateById(cart));
    }

    /**
     * 根据ID查询购物车商品。
     */
    @GetMapping("/{id}")
    @Operation(summary = "根据ID查询购物车商品")
    public Result<Cart> getById(@PathVariable(name = "id") Long id) {
        log.info("查询购物车商品:{}", id);
        log.info("查询购物车商品");
        Cart cart = cartService.getById(id);
        if (cart == null) {
            return Result.fail("购物车记录不存在");
        }
        if (!cart.getUserId().equals(StpUtil.getLoginIdAsInt())) {
            return Result.fail("无权查看该购物车记录");
        }
        return Result.success(cart);
    }

    /**
     * 分页查询购物车。
     */
    @GetMapping("/page")
    @Operation(summary = "分页查询购物车")
    public Result<Page<Cart>> page(
            @RequestParam(name = "pageNum", defaultValue = "1") Integer pageNum,
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(name = "selected", required = false) Integer selected) {
        log.info("查询分页购物车");
        return Result.success(cartService.pageCart(pageNum, pageSize, StpUtil.getLoginIdAsInt(), selected));
    }

    /**
     * 清空当前登录用户的全部购物车行（供订单服务 Feign 或前端调用）。
     */
    @DeleteMapping("/clear")
    @Operation(summary = "清空当前用户购物车")
    public Result<Boolean> clearMyCart() {
        Integer uid = StpUtil.getLoginIdAsInt();
        return Result.success(cartService.clearByUserId(uid));
    }

    /**
     * 删除购物车商品。
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除购物车商品")
    public Result<Boolean> delete(@PathVariable(name = "id") Long id) {
        Cart cart = cartService.getById(id);
        if (cart == null) {
            return Result.fail("购物车记录不存在");
        }
        if (!cart.getUserId().equals(StpUtil.getLoginIdAsInt())) {
            return Result.fail("无权删除该购物车记录");
        }
        return Result.success(cartService.removeById(id));
    }
}
