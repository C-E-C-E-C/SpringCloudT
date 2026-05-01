package org.example.order.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.example.common.pojo.Result;
import org.example.order.entity.Order;
import org.example.order.service.OrderService;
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
 * 订单控制层。
 */
@RestController
@RequestMapping("/api/order")
@Tag(name = "订单管理")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    /**
     * 新增订单。
     */
    @PostMapping
    @Operation(summary = "新增订单")
    public Result<Boolean> save(@RequestBody Order order) {
        order.setUserId(StpUtil.getLoginIdAsInt());
        return Result.success(orderService.save(order));
    }

    /**
     * 修改订单。
     */
    @PutMapping
    @Operation(summary = "修改订单")
    public Result<Boolean> update(@RequestBody Order order) {
        if (order.getId() == null) {
            return Result.fail("订单ID不能为空");
        }
        Order existing = orderService.getById(order.getId());
        if (existing == null) {
            return Result.fail("订单不存在");
        }
        if (!existing.getUserId().equals(StpUtil.getLoginIdAsInt())) {
            return Result.fail("无权操作该订单");
        }
        order.setUserId(StpUtil.getLoginIdAsInt());
        return Result.success(orderService.updateById(order));
    }

    /**
     * 根据ID查询订单。
     */
    @GetMapping("/{id}")
    @Operation(summary = "根据ID查询订单")
    public Result<Order> getById(@PathVariable(name = "id") Long id) {
        Order order = orderService.getById(id);
        if (order == null) {
            return Result.fail("订单不存在");
        }
        if (!order.getUserId().equals(StpUtil.getLoginIdAsInt())) {
            return Result.fail("无权查看该订单");
        }
        return Result.success(order);
    }

    /**
     * 分页查询订单。
     */
    @GetMapping("/page")
    @Operation(summary = "分页查询订单")
    public Result<Page<Order>> page(
            @RequestParam(name = "pageNum", defaultValue = "1") Integer pageNum,
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(name = "orderNo", required = false) String orderNo,
            @RequestParam(name = "status", required = false) Integer status) {
        return Result.success(
                orderService.pageOrder(pageNum, pageSize, orderNo, StpUtil.getLoginIdAsInt(), status));
    }

    /**
     * 删除订单。
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除订单")
    public Result<Boolean> delete(@PathVariable(name = "id") Long id) {
        Order order = orderService.getById(id);
        if (order == null) {
            return Result.fail("订单不存在");
        }
        if (!order.getUserId().equals(StpUtil.getLoginIdAsInt())) {
            return Result.fail("无权删除该订单");
        }
        return Result.success(orderService.removeById(id));
    }
}
