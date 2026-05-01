package org.example.order.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import java.math.BigDecimal;
import java.math.RoundingMode;

import lombok.extern.slf4j.Slf4j;
import org.example.common.feign.ProductClient;
import org.example.common.pojo.Result;
import org.example.common.pojo.dto.ProductRemoteDTO;
import org.example.order.entity.Order;
import org.example.order.entity.OrderItem;
import org.example.order.mapper.OrderItemMapper;
import org.example.order.service.OrderItemService;
import org.example.order.service.OrderService;
import org.springframework.stereotype.Service;


@Slf4j

/*
  订单项业务实现。
 */
@Service
public class OrderItemServiceImpl extends ServiceImpl<OrderItemMapper, OrderItem> implements OrderItemService {

    private static final int STATUS_ON_SHELF = 1;

    private final ProductClient productClient;

    private final OrderService orderService;

    public OrderItemServiceImpl(ProductClient productClient, OrderService orderService) {
        this.productClient = productClient;
        this.orderService = orderService;
    }

    @Override
    public Page<OrderItem> pageOrderItem(Integer pageNum, Integer pageSize, String orderNo, Long orderId) {
        Page<OrderItem> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<OrderItem> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(orderNo != null && !orderNo.isBlank(), OrderItem::getOrderNo, orderNo)
                .eq(orderId != null, OrderItem::getOrderId, orderId)
                .orderByDesc(OrderItem::getId);
        return page(page, queryWrapper);
    }

    @Override
    public boolean save(OrderItem entity) {
        log.info("保存订单项：{}", entity);

        if (entity.getOrderId() == null) {
            throw new IllegalArgumentException("订单ID不能为空");
        }
        Order order = orderService.getById(entity.getOrderId());
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        if (!order.getUserId().equals(StpUtil.getLoginIdAsInt())) {
            throw new IllegalArgumentException("无权向该订单添加商品");
        }
        if (entity.getProductId() == null) {
            throw new IllegalArgumentException("商品ID不能为空");
        }
        if (entity.getQuantity() == null || entity.getQuantity() < 1) {
            throw new IllegalArgumentException("购买数量无效");
        }
        Result<ProductRemoteDTO> remote = productClient.getById(entity.getProductId());
        if (remote == null || remote.getCode() == null || remote.getCode() != 200 || remote.getData() == null) {
            throw new IllegalArgumentException("商品不存在或暂时无法查询");
        }
        ProductRemoteDTO p = remote.getData();
        if (p.getStatus() == null || p.getStatus() != STATUS_ON_SHELF) {
            throw new IllegalArgumentException("商品已下架");
        }
        if (p.getStock() == null || p.getStock() < entity.getQuantity()) {
            throw new IllegalArgumentException("库存不足");
        }
        if (p.getPrice() == null) {
            throw new IllegalArgumentException("商品价格异常");
        }
        entity.setPrice(p.getPrice());
        if (p.getName() != null) {
            entity.setProductName(p.getName());
        }
        if (p.getMainImage() != null) {
            entity.setProductImage(p.getMainImage());
        }
        BigDecimal lineTotal = p.getPrice().multiply(BigDecimal.valueOf(entity.getQuantity()));
        entity.setTotalPrice(lineTotal.setScale(2, RoundingMode.HALF_UP));
        return super.save(entity);
    }
}