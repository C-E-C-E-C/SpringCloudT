package org.example.order.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.example.common.pojo.Result;
import org.example.order.entity.Order;
import org.example.order.mq.OrderCartClearPublisher;
import org.example.order.service.OrderService;
import org.example.order.support.OrderNoGenerator;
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
@RestController
@RequestMapping("/api/order")
@Tag(name = "订单管理")
public class OrderController {

    private final OrderService orderService;

    private final OrderCartClearPublisher orderCartClearPublisher;

    public OrderController(OrderService orderService, OrderCartClearPublisher orderCartClearPublisher) {
        this.orderService = orderService;
        this.orderCartClearPublisher = orderCartClearPublisher;
    }

    /**
     * 新增订单：orderNo 始终由服务端生成，忽略请求体中的 orderNo。
     * 成功返回持久化后的订单（含 id、orderNo），便于前端继续创建订单明细。
     */
    @PostMapping
    @Operation(summary = "新增订单")
    public Result<Order> save(@RequestBody Order order) {
        log.info("新增订单 {}", order);

        order.setUserId(StpUtil.getLoginIdAsInt());
        order.setOrderNo(OrderNoGenerator.next());

        boolean saved = orderService.save(order);
        if (!saved) {
            return Result.fail("订单保存失败");
        }
        try {
            orderCartClearPublisher.publishClearCartAfterOrder(order.getUserId(), order.getOrderNo());
        } catch (Exception e) {
            log.warn("订单已创建，但投递清空购物车消息失败", e);
        }

        return Result.success(order);
    }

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