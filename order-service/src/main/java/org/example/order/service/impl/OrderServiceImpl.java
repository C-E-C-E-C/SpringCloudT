package org.example.order.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import java.time.LocalDateTime;
import org.example.order.entity.Order;
import org.example.order.mapper.OrderMapper;
import org.example.order.service.OrderService;
import org.springframework.stereotype.Service;

/**
 * 订单业务实现。
 */
@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {

    @Override
    public Page<Order> pageOrder(Integer pageNum, Integer pageSize, String orderNo, Integer userId, Integer status) {
        Page<Order> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Order> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(orderNo != null && !orderNo.isBlank(), Order::getOrderNo, orderNo)
                .eq(userId != null, Order::getUserId, userId)
                .eq(status != null, Order::getStatus, status)
                .orderByDesc(Order::getCreateTime)
                .orderByDesc(Order::getId);
        return page(page, queryWrapper);
    }

    @Override
    public Order getByOrderNoAndUserId(String orderNo, Integer userId) {
        if (orderNo == null || orderNo.isBlank() || userId == null) {
            return null;
        }
        return getOne(new LambdaQueryWrapper<Order>()
                .eq(Order::getOrderNo, orderNo)
                .eq(Order::getUserId, userId)
                .last("LIMIT 1"));
    }

    @Override
    public boolean save(Order entity) {
        if (entity.getStatus() == null) {
            entity.setStatus(0);
        }
        if (entity.getCreateTime() == null) {
            entity.setCreateTime(LocalDateTime.now());
        }
        return super.save(entity);
    }

    @Override
    public boolean updateById(Order entity) {
        return super.updateById(entity);
    }
}