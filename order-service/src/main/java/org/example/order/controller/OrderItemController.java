package org.example.order.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.example.common.pojo.Result;
import org.example.order.entity.Order;
import org.example.order.entity.OrderItem;
import org.example.order.service.OrderItemService;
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


@Slf4j
/**
 * 订单项控制层。
 */
@RestController
@RequestMapping("/api/order-item")
@Tag(name = "订单项管理")
public class OrderItemController {

    private final OrderItemService orderItemService;
    private final OrderService orderService;

    public OrderItemController(OrderItemService orderItemService, OrderService orderService) {
        this.orderItemService = orderItemService;
        this.orderService = orderService;
    }

    /**
     * 新增订单项。
     */
    @PostMapping
    @Operation(summary = "新增订单项")
    public Result<Boolean> save(@RequestBody OrderItem orderItem) {
        log.info("新增订单项"+orderItem);
        return Result.success(orderItemService.save(orderItem));
    }

    /**
     * 修改订单项。
     */
    @PutMapping
    @Operation(summary = "修改订单项")
    public Result<Boolean> update(@RequestBody OrderItem orderItem) {
        if (orderItem.getId() == null) {
            return Result.fail("订单项ID不能为空");
        }
        OrderItem existing = orderItemService.getById(orderItem.getId());
        if (existing == null) {
            return Result.fail("订单项不存在");
        }
        String deny = assertOrderOwnedByLogin(existing.getOrderId());
        if (deny != null) {
            return Result.fail(deny);
        }
        if (orderItem.getOrderId() != null && !orderItem.getOrderId().equals(existing.getOrderId())) {
            String denyNew = assertOrderOwnedByLogin(orderItem.getOrderId());
            if (denyNew != null) {
                return Result.fail(denyNew);
            }
        }
        return Result.success(orderItemService.updateById(orderItem));
    }

    /**
     * 根据ID查询订单项。
     */
    @GetMapping("/{id}")
    @Operation(summary = "根据ID查询订单项")
    public Result<OrderItem> getById(@PathVariable(name = "id") Long id) {
        OrderItem item = orderItemService.getById(id);
        if (item == null) {
            return Result.fail("订单项不存在");
        }
        String deny = assertOrderOwnedByLogin(item.getOrderId());
        if (deny != null) {
            return Result.fail(deny);
        }
        return Result.success(item);
    }

    /**
     * 分页查询订单项。
     */
    @GetMapping("/page")
    @Operation(summary = "分页查询订单项")
    public Result<Page<OrderItem>> page(
            @RequestParam(name = "pageNum", defaultValue = "1") Integer pageNum,
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(name = "orderNo", required = false) String orderNo,
            @RequestParam(name = "orderId", required = false) Long orderId) {
        Long resolvedOrderId = orderId;
        if (resolvedOrderId == null && orderNo != null && !orderNo.isBlank()) {
            Order o = orderService.getByOrderNoAndUserId(orderNo, StpUtil.getLoginIdAsInt());
            if (o == null) {
                return Result.fail("订单不存在或无权访问");
            }
            resolvedOrderId = o.getId();
        }
        if (resolvedOrderId == null) {
            return Result.fail("请指定 orderId 或 orderNo");
        }
        String deny = assertOrderOwnedByLogin(resolvedOrderId);
        if (deny != null) {
            return Result.fail(deny);
        }
        return Result.success(orderItemService.pageOrderItem(pageNum, pageSize, orderNo, resolvedOrderId));
    }

    /**
     * 删除订单项。
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除订单项")
    public Result<Boolean> delete(@PathVariable(name = "id") Long id) {
        OrderItem item = orderItemService.getById(id);
        if (item == null) {
            return Result.fail("订单项不存在");
        }
        String deny = assertOrderOwnedByLogin(item.getOrderId());
        if (deny != null) {
            return Result.fail(deny);
        }
        return Result.success(orderItemService.removeById(id));
    }

    /**
     * @return null 表示通过；否则为错误提示文案
     */
    private String assertOrderOwnedByLogin(Long orderId) {
        if (orderId == null) {
            return "订单ID不能为空";
        }
        Order order = orderService.getById(orderId);
        if (order == null) {
            return "订单不存在";
        }
        if (!order.getUserId().equals(StpUtil.getLoginIdAsInt())) {
            return "无权访问该订单";
        }
        return null;
    }
}
